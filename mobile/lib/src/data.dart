import 'dart:convert';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:http/http.dart' as http;
import 'models.dart';

class AppointmentApi {
  AppointmentApi(this.baseUrl, {http.Client? client})
      : client = client ?? http.Client();
  factory AppointmentApi.fromEnvironment() =>
      AppointmentApi(const String.fromEnvironment('API_BASE_URL',
          defaultValue: 'http://localhost:8080/api/v1'));
  final String baseUrl;
  final http.Client client;
  Future<dynamic> request(String method, String path,
      {Object? body, String? token, Map<String, String>? headers}) async {
    final request = http.Request(method, Uri.parse('$baseUrl$path'));
    request.headers.addAll({
      'Accept': 'application/json',
      if (body != null) 'Content-Type': 'application/json',
      if (token != null) 'Authorization': 'Bearer $token',
      ...?headers
    });
    if (body != null) request.body = jsonEncode(body);
    final streamed =
        await client.send(request).timeout(const Duration(seconds: 10));
    final response = await http.Response.fromStream(streamed);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      var message = response.statusCode == 401
          ? 'Your session has expired.'
          : 'Request failed. Please try again.';
      try {
        final problem = jsonDecode(response.body) as Map<String, dynamic>;
        message = problem['message'] as String? ?? message;
      } catch (_) {}
      throw ApiException(message, statusCode: response.statusCode);
    }
    if (response.body.isEmpty) return null;
    return jsonDecode(response.body);
  }
}

class ApiException implements Exception {
  const ApiException(this.message, {this.statusCode});
  final String message;
  final int? statusCode;
  @override
  String toString() => message;
}

class SecureSessionStore {
  const SecureSessionStore();
  static const _storage = FlutterSecureStorage(
      aOptions: AndroidOptions(encryptedSharedPreferences: true));
  Future<void> save(AuthSession s) async {
    await _storage.write(key: 'access_token', value: s.accessToken);
    await _storage.write(key: 'refresh_token', value: s.refreshToken);
    await _storage.write(key: 'user_id', value: s.user.id);
    await _storage.write(key: 'user_name', value: s.user.name);
    await _storage.write(key: 'user_email', value: s.user.email);
  }

  Future<AuthSession?> read() async {
    final v = await _storage.readAll();
    final access = v['access_token'];
    final refresh = v['refresh_token'];
    if (access == null || refresh == null) return null;
    return AuthSession(
        accessToken: access,
        refreshToken: refresh,
        user: UserProfile(
            id: v['user_id'] ?? '',
            name: v['user_name'] ?? 'Customer',
            email: v['user_email'] ?? ''));
  }

  Future<void> clear() => _storage.deleteAll();
}

class AppointmentRepository {
  AppointmentRepository(this.api);
  final AppointmentApi api;
  String? _accessToken;
  String? _refreshToken;
  Future<AuthSession>? _refreshInFlight;
  List<ServiceOffering> _services = const [];
  Future<void> Function(AuthSession)? onSessionChanged;
  Future<void> Function()? onSessionExpired;
  void useSession(AuthSession s) {
    _accessToken = s.accessToken;
    _refreshToken = s.refreshToken;
  }

  void clearSession() {
    _accessToken = null;
    _refreshToken = null;
  }

  Future<AuthSession> login(String email, String password) async {
    final json = await api.request('POST', '/auth/login',
        body: {'email': email, 'password': password}) as Map<String, dynamic>;
    final s = AuthSession.fromJson(json);
    useSession(s);
    return s;
  }

  Future<AuthSession> register(
      String name, String email, String password) async {
    final json = await api.request('POST', '/auth/register', body: {
      'fullName': name.trim(),
      'email': email.trim(),
      'password': password,
      'phone': null
    }) as Map<String, dynamic>;
    final s = AuthSession.fromJson(json);
    useSession(s);
    return s;
  }

  Future<AuthSession> refresh(String refreshToken) async {
    final json = await api.request('POST', '/auth/refresh',
        body: {'refreshToken': refreshToken}) as Map<String, dynamic>;
    final s = AuthSession.fromJson(json);
    useSession(s);
    if (onSessionChanged != null) await onSessionChanged!(s);
    return s;
  }

  Future<void> logout(String refreshToken) async {
    try {
      await api.request('POST', '/auth/logout',
          body: {'refreshToken': refreshToken});
    } finally {
      clearSession();
    }
  }

  Future<void> requestPasswordReset(String email) async {
    await api.request('POST', '/auth/forgot-password',
        body: {'email': email.trim()});
  }

  Future<void> resetPassword(String token, String newPassword) async {
    await api.request('POST', '/auth/reset-password',
        body: {'token': token.trim(), 'newPassword': newPassword});
  }

  Future<List<ServiceOffering>> services() async {
    final json = await api.request('GET', '/services') as List<dynamic>;
    _services = json
        .map((e) => ServiceOffering.fromJson(e as Map<String, dynamic>))
        .toList();
    return _services;
  }

  Future<List<TimeSlot>> slots(String serviceId, {DateTime? date}) async {
    final d = date ?? DateTime.now().add(const Duration(days: 1));
    final value =
        '${d.year.toString().padLeft(4, '0')}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';
    final json = await api.request('GET',
            '/availability?serviceId=${Uri.encodeQueryComponent(serviceId)}&date=$value')
        as List<dynamic>;
    return json
        .map((e) => TimeSlot.fromJson(e as Map<String, dynamic>))
        .toList();
  }

  Future<List<CustomerAppointment>> appointments() async {
    final json = await _authorized('GET', '/appointments/me') as List<dynamic>;
    final names = {for (final s in _services) s.id: s.name};
    return json
        .map((e) =>
            CustomerAppointment.fromJson(e as Map<String, dynamic>, names))
        .toList();
  }

  Future<CustomerAppointment> book(
      ServiceOffering service, TimeSlot slot) async {
    final json = await _authorized('POST', '/appointments', headers: {
      'Idempotency-Key': _key()
    }, body: {
      'serviceId': service.id,
      'staffId': slot.staffId,
      'startTime': slot.start.toUtc().toIso8601String(),
      'notes': null
    }) as Map<String, dynamic>;
    return CustomerAppointment.fromJson(json, {service.id: service.name});
  }

  Future<CustomerAppointment> cancel(CustomerAppointment a) async {
    final json = await _authorized('PATCH', '/appointments/${a.id}/cancel')
        as Map<String, dynamic>;
    return CustomerAppointment.fromJson(json, {a.serviceId: a.serviceName});
  }

  Future<CustomerAppointment> reschedule(
      CustomerAppointment a, DateTime start) async {
    final json = await _authorized('PATCH', '/appointments/${a.id}/reschedule',
            headers: {'Idempotency-Key': _key()},
            body: {'startTime': start.toUtc().toIso8601String()})
        as Map<String, dynamic>;
    return CustomerAppointment.fromJson(json, {a.serviceId: a.serviceName});
  }

  Future<Map<String, dynamic>> assistantChat(String message,
      {String? serviceId, DateTime? selectedStartTime}) async {
    final d = DateTime.now().add(const Duration(days: 1));
    final date =
        '${d.year.toString().padLeft(4, '0')}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';
    return await _authorized('POST', '/assistant/chat', body: {
      'message': message,
      'serviceId': serviceId,
      'date': serviceId == null ? null : date,
      'selectedStartTime': selectedStartTime?.toUtc().toIso8601String()
    }) as Map<String, dynamic>;
  }

  Future<CustomerAppointment> confirmAssistant(String actionId) async {
    final json = await _authorized(
        'POST', '/assistant/actions/$actionId/confirm',
        headers: {'Idempotency-Key': _key()}) as Map<String, dynamic>;
    return CustomerAppointment.fromJson(
        json, {for (final s in _services) s.id: s.name});
  }

  Future<dynamic> _authorized(String method, String path,
      {Object? body, Map<String, String>? headers}) async {
    try {
      return await api.request(method, path,
          token: _token, body: body, headers: headers);
    } on ApiException catch (error) {
      if (error.statusCode != 401 || _refreshToken == null) rethrow;
      try {
        await _refreshAccessOnce();
      } catch (_) {
        clearSession();
        if (onSessionExpired != null) await onSessionExpired!();
        rethrow;
      }
      return api.request(method, path,
          token: _token, body: body, headers: headers);
    }
  }

  Future<AuthSession> _refreshAccessOnce() async {
    final active = _refreshInFlight;
    if (active != null) return active;
    final refreshToken = _refreshToken;
    if (refreshToken == null) {
      throw const ApiException('Please sign in again.', statusCode: 401);
    }
    final operation = refresh(refreshToken);
    _refreshInFlight = operation;
    try {
      return await operation;
    } finally {
      if (identical(_refreshInFlight, operation)) _refreshInFlight = null;
    }
  }

  String get _token {
    final value = _accessToken;
    if (value == null) {
      throw const ApiException('Please sign in again.', statusCode: 401);
    }
    return value;
  }

  String _key() =>
      '${DateTime.now().microsecondsSinceEpoch}-${_accessToken.hashCode}';
}
