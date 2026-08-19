import 'package:appointment_booking/src/models.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('appointment copyWith preserves immutable details', () {
    final original = CustomerAppointment(
        id: '1',
        serviceId: 'service-1',
        staffId: 'staff-1',
        serviceName: 'Consultation',
        staffName: 'Dr. Chen',
        start: DateTime.utc(2026, 8, 20),
        status: AppointmentStatus.confirmed);
    final cancelled = original.copyWith(status: AppointmentStatus.cancelled);
    expect(cancelled.serviceName, original.serviceName);
    expect(cancelled.status, AppointmentStatus.cancelled);
  });
}
