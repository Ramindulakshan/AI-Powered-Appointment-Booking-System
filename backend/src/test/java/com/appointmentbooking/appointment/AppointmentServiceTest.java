package com.appointmentbooking.appointment;
import static org.assertj.core.api.Assertions.assertThat;import java.time.Instant;import org.junit.jupiter.api.Test;
class AppointmentServiceTest{@Test void floorsToFiveMinuteReservationBoundary(){assertThat(AppointmentService.floor5(Instant.parse("2026-08-19T10:07:59Z"))).isEqualTo(Instant.parse("2026-08-19T10:05:00Z"));}}
