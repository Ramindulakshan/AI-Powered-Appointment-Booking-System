package com.appointmentbooking;
import static org.assertj.core.api.Assertions.assertThat;import org.junit.jupiter.api.Test;
class ArchitectureSmokeTest{@Test void applicationTypeExists(){assertThat(AppointmentBookingApplication.class).isNotNull();}}
