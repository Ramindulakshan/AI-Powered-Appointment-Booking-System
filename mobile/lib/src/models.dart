enum AsyncStatus { idle, loading, success, empty, error }

enum AppointmentStatus { confirmed, completed, cancelled, noShow }

class UserProfile {
  const UserProfile(
      {required this.id, required this.name, required this.email});
  factory UserProfile.fromJson(Map<String, dynamic> json) => UserProfile(
      id: json['id'] as String,
      name: (json['fullName'] ?? json['name']) as String,
      email: json['email'] as String);
  final String id;
  final String name;
  final String email;
}

class AuthSession {
  const AuthSession(
      {required this.accessToken,
      required this.refreshToken,
      required this.user});
  factory AuthSession.fromJson(Map<String, dynamic> json) => AuthSession(
      accessToken: json['accessToken'] as String,
      refreshToken: json['refreshToken'] as String,
      user: UserProfile.fromJson(json['user'] as Map<String, dynamic>));
  final String accessToken;
  final String refreshToken;
  final UserProfile user;
}

class ServiceOffering {
  const ServiceOffering(
      {required this.id,
      required this.name,
      required this.description,
      required this.durationMinutes,
      required this.priceMinor,
      required this.currency});
  factory ServiceOffering.fromJson(Map<String, dynamic> json) =>
      ServiceOffering(
          id: json['id'] as String,
          name: json['name'] as String,
          description: (json['description'] ?? '') as String,
          durationMinutes: (json['durationMinutes'] as num).toInt(),
          priceMinor: (json['priceMinor'] as num).toInt(),
          currency: json['currency'] as String);
  final String id;
  final String name;
  final String description;
  final int durationMinutes;
  final int priceMinor;
  final String currency;
}

class TimeSlot {
  const TimeSlot(
      {required this.id,
      required this.staffId,
      required this.start,
      required this.end,
      required this.staffName});
  factory TimeSlot.fromJson(Map<String, dynamic> json) {
    final staffId = json['staffId'] as String;
    final start = DateTime.parse(json['startTime'] as String).toLocal();
    return TimeSlot(
        id: '$staffId-${start.toUtc().toIso8601String()}',
        staffId: staffId,
        start: start,
        end: DateTime.parse(json['endTime'] as String).toLocal(),
        staffName: (json['staffName'] ?? 'Available provider') as String);
  }
  final String id;
  final String staffId;
  final DateTime start;
  final DateTime end;
  final String staffName;
}

class CustomerAppointment {
  const CustomerAppointment(
      {required this.id,
      required this.serviceId,
      required this.staffId,
      required this.serviceName,
      required this.staffName,
      required this.start,
      required this.status});
  factory CustomerAppointment.fromJson(
      Map<String, dynamic> json, Map<String, String> serviceNames) {
    final raw = (json['status'] as String? ?? 'CONFIRMED').toUpperCase();
    final status = switch (raw) {
      'COMPLETED' => AppointmentStatus.completed,
      'CANCELLED' => AppointmentStatus.cancelled,
      'NO_SHOW' => AppointmentStatus.noShow,
      _ => AppointmentStatus.confirmed
    };
    final serviceId = json['serviceId'] as String;
    return CustomerAppointment(
        id: json['id'] as String,
        serviceId: serviceId,
        staffId: json['staffId'] as String,
        serviceName: (json['serviceName'] ??
            serviceNames[serviceId] ??
            'Appointment') as String,
        staffName: (json['staffName'] ?? 'Your provider') as String,
        start: DateTime.parse(json['startTime'] as String).toLocal(),
        status: status);
  }
  final String id;
  final String serviceId;
  final String staffId;
  final String serviceName;
  final String staffName;
  final DateTime start;
  final AppointmentStatus status;
  CustomerAppointment copyWith({DateTime? start, AppointmentStatus? status}) =>
      CustomerAppointment(
          id: id,
          serviceId: serviceId,
          staffId: staffId,
          serviceName: serviceName,
          staffName: staffName,
          start: start ?? this.start,
          status: status ?? this.status);
}

class AssistantMessage {
  const AssistantMessage(
      {required this.text,
      required this.fromCustomer,
      this.requiresConfirmation = false,
      this.pendingActionId});
  final String text;
  final bool fromCustomer;
  final bool requiresConfirmation;
  final String? pendingActionId;
}
