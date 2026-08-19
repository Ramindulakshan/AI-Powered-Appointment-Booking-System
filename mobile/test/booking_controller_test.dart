import 'package:appointment_booking/src/data.dart';
import 'package:appointment_booking/src/models.dart';
import 'package:appointment_booking/src/state.dart';
import 'package:flutter_test/flutter_test.dart';

class FakeRepository extends AppointmentRepository {
  FakeRepository() : super(AppointmentApi('http://localhost'));
  static const service = ServiceOffering(
      id: 'service-1',
      name: 'Consultation',
      description: 'Care',
      durationMinutes: 30,
      priceMinor: 1000,
      currency: 'USD');
  static final slot = TimeSlot(
      id: 'slot-1',
      staffId: 'staff-1',
      start: DateTime.utc(2026, 8, 20, 9),
      end: DateTime.utc(2026, 8, 20, 9, 30),
      staffName: 'Dr. Chen');
  @override
  Future<List<ServiceOffering>> services() async => [service];
  @override
  Future<List<CustomerAppointment>> appointments() async => [];
  @override
  Future<List<TimeSlot>> slots(String serviceId, {DateTime? date}) async =>
      [slot];
  @override
  Future<CustomerAppointment> book(
          ServiceOffering service, TimeSlot slot) async =>
      CustomerAppointment(
          id: 'appointment-1',
          serviceId: service.id,
          staffId: slot.staffId,
          serviceName: service.name,
          staffName: slot.staffName,
          start: slot.start,
          status: AppointmentStatus.confirmed);
  @override
  Future<CustomerAppointment> reschedule(
          CustomerAppointment a, DateTime start) async =>
      a.copyWith(start: start);
  @override
  Future<CustomerAppointment> cancel(CustomerAppointment a) async =>
      a.copyWith(status: AppointmentStatus.cancelled);
}

void main() {
  test('booking, rescheduling, and cancellation update visible state',
      () async {
    final controller = BookingController(FakeRepository());
    await controller.load();
    await controller.selectService(controller.services.first);
    final slot = controller.slots.first;
    expect(await controller.book(slot), isTrue);
    final appointment = controller.appointments.first;
    expect(await controller.reschedule(appointment), isTrue);
    expect(controller.appointments.first.start,
        slot.start.add(const Duration(days: 1)));
    expect(await controller.cancel(controller.appointments.first), isTrue);
    expect(controller.appointments.first.status, AppointmentStatus.cancelled);
  });
}
