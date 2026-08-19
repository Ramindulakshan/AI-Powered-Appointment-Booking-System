package com.appointmentbooking.staff;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.appointmentbooking.audit.PrivilegedAuditService;
import com.appointmentbooking.auth.AccountProvisioningService;
import com.appointmentbooking.servicecatalog.BookableService;
import com.appointmentbooking.servicecatalog.BookableServiceRepository;
import com.appointmentbooking.shared.AdminIdempotencyService;
import com.appointmentbooking.shared.ApiException;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StaffApplicationServiceTest {
  @Test void rejectsInvalidTimeZoneBeforeProvisioning() {
    var subject=subject(mock(BookableServiceRepository.class));
    var command=new StaffApplicationService.StaffCommand("staff@example.com","Staff",null,Set.of("service"),"Mars/Olympus",
        Map.of(DayOfWeek.MONDAY,List.of(new StaffProfile.WorkingPeriod(LocalTime.of(9,0),LocalTime.of(17,0)))),true);
    assertThatThrownBy(()->subject.create("admin","key",command)).isInstanceOf(ApiException.class).hasMessageContaining("IANA");
  }

  @Test void rejectsOverlappingWorkingPeriods() {
    var services=mock(BookableServiceRepository.class);var now=Instant.now();
    when(services.findAllById(Set.of("service"))).thenReturn(List.of(new BookableService("service","service","Service",null,30,0,"USD",true,now,now,0L)));
    var subject=subject(services);
    var command=new StaffApplicationService.StaffCommand("staff@example.com","Staff",null,Set.of("service"),"UTC",
        Map.of(DayOfWeek.MONDAY,List.of(new StaffProfile.WorkingPeriod(LocalTime.of(9,0),LocalTime.of(12,0)),new StaffProfile.WorkingPeriod(LocalTime.of(11,0),LocalTime.of(13,0)))),true);
    assertThatThrownBy(()->subject.create("admin","key",command)).isInstanceOf(ApiException.class).hasMessageContaining("overlap");
  }

  private StaffApplicationService subject(BookableServiceRepository services){return new StaffApplicationService(mock(StaffRepository.class),services,mock(AccountProvisioningService.class),mock(AdminIdempotencyService.class),mock(PrivilegedAuditService.class));}
}
