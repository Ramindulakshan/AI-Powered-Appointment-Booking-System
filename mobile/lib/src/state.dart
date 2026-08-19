import 'package:flutter/foundation.dart';
import 'data.dart';
import 'models.dart';

class SessionController extends ChangeNotifier {
  SessionController(this.repository, this.store) {
    repository.onSessionChanged = (value) async {
      session = value;
      await store.save(value);
      notifyListeners();
    };
    repository.onSessionExpired = () async {
      await store.clear();
      session = null;
      status = AsyncStatus.success;
      notifyListeners();
    };
  }
  final AppointmentRepository repository;
  final SecureSessionStore store;
  AsyncStatus status = AsyncStatus.loading;
  AuthSession? session;
  String? error;
  Future<void> restore() async {
    try {
      final saved = await store.read();
      if (saved != null) {
        session = await repository.refresh(saved.refreshToken);
        await store.save(session!);
      }
      status = AsyncStatus.success;
    } catch (_) {
      await store.clear();
      repository.clearSession();
      session = null;
      status = AsyncStatus.success;
    }
    notifyListeners();
  }

  Future<bool> login(String email, String password) =>
      _authenticate(() => repository.login(email.trim(), password));
  Future<bool> register(String name, String email, String password) =>
      _authenticate(() => repository.register(name, email, password));
  Future<bool> _authenticate(Future<AuthSession> Function() op) async {
    status = AsyncStatus.loading;
    error = null;
    notifyListeners();
    try {
      session = await op();
      await store.save(session!);
      status = AsyncStatus.success;
      notifyListeners();
      return true;
    } catch (e) {
      status = AsyncStatus.error;
      error = e.toString();
      notifyListeners();
      return false;
    }
  }

  Future<void> logout() async {
    final current = session;
    if (current != null) {
      try {
        await repository.logout(current.refreshToken);
      } catch (_) {}
    }
    await store.clear();
    repository.clearSession();
    session = null;
    status = AsyncStatus.success;
    notifyListeners();
  }
}

class BookingController extends ChangeNotifier {
  BookingController(this.repository);
  final AppointmentRepository repository;
  AsyncStatus status = AsyncStatus.idle;
  AsyncStatus slotsStatus = AsyncStatus.idle;
  String? error;
  List<ServiceOffering> services = [];
  List<CustomerAppointment> appointments = [];
  List<TimeSlot> slots = [];
  ServiceOffering? selectedService;
  Future<void> load() async {
    status = AsyncStatus.loading;
    error = null;
    notifyListeners();
    try {
      services = await repository.services();
      appointments = await repository.appointments();
      status = services.isEmpty ? AsyncStatus.empty : AsyncStatus.success;
    } catch (e) {
      status = AsyncStatus.error;
      error = e.toString();
    }
    notifyListeners();
  }

  Future<void> selectService(ServiceOffering s) async {
    selectedService = s;
    slots = [];
    slotsStatus = AsyncStatus.loading;
    notifyListeners();
    try {
      slots = await repository.slots(s.id);
      slotsStatus = slots.isEmpty ? AsyncStatus.empty : AsyncStatus.success;
      error = null;
    } catch (e) {
      slotsStatus = AsyncStatus.error;
      error = e.toString();
    }
    notifyListeners();
  }

  Future<bool> book(TimeSlot slot) async {
    try {
      final value = await repository.book(selectedService!, slot);
      appointments = [value, ...appointments];
      slots = slots.where((e) => e.id != slot.id).toList();
      error = null;
      notifyListeners();
      return true;
    } catch (e) {
      error = e.toString();
      notifyListeners();
      return false;
    }
  }

  Future<bool> cancel(CustomerAppointment a) async {
    try {
      _replace(await repository.cancel(a));
      return true;
    } catch (e) {
      error = e.toString();
      notifyListeners();
      return false;
    }
  }

  Future<bool> reschedule(CustomerAppointment a) async {
    try {
      final changed =
          await repository.reschedule(a, a.start.add(const Duration(days: 1)));
      appointments = [
        changed,
        ...appointments
            .where((item) => item.id != a.id && item.id != changed.id)
      ];
      error = null;
      notifyListeners();
      return true;
    } catch (e) {
      error = e.toString();
      notifyListeners();
      return false;
    }
  }

  Future<bool> rescheduleAt(CustomerAppointment a, DateTime start) async {
    try {
      final changed = await repository.reschedule(a, start);
      appointments = [
        changed,
        ...appointments
            .where((item) => item.id != a.id && item.id != changed.id)
      ];
      error = null;
      notifyListeners();
      return true;
    } catch (e) {
      error = e.toString();
      notifyListeners();
      return false;
    }
  }

  void addAppointment(CustomerAppointment a) {
    appointments = [a, ...appointments.where((e) => e.id != a.id)];
    notifyListeners();
  }

  void _replace(CustomerAppointment a) {
    appointments = appointments.map((e) => e.id == a.id ? a : e).toList();
    error = null;
    notifyListeners();
  }
}
