package com.appointmentbooking.servicecatalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.appointmentbooking.audit.PrivilegedAuditService;
import com.appointmentbooking.shared.AdminIdempotencyRecord;
import com.appointmentbooking.shared.AdminIdempotencyRepository;
import com.appointmentbooking.shared.AdminIdempotencyService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ServiceCatalogApplicationServiceTest {
  @Test void normalizesAndCreatesInactiveServiceWithMinorUnitPrice() {
    var services=mock(BookableServiceRepository.class);
    when(services.findByNormalizedName("general consultation")).thenReturn(Optional.empty());
    when(services.findByNameIgnoreCase("General   Consultation")).thenReturn(Optional.empty());
    when(services.save(any())).thenAnswer(invocation->{var value=(BookableService)invocation.getArgument(0);return new BookableService("service-1",value.normalizedName(),value.name(),value.description(),value.durationMinutes(),value.priceMinor(),value.currency(),value.active(),value.createdAt(),value.updatedAt(),0L);});
    var claims=mock(AdminIdempotencyRepository.class);
    when(claims.insert(any(AdminIdempotencyRecord.class))).thenAnswer(invocation->{var value=(AdminIdempotencyRecord)invocation.getArgument(0);return new AdminIdempotencyRecord("claim-1",value.actorId(),value.operation(),value.key(),value.payloadHash(),value.state(),value.resourceId(),value.createdAt(),value.expiresAt());});
    when(claims.save(any())).thenAnswer(invocation->invocation.getArgument(0));
    var subject=new ServiceCatalogApplicationService(services,new AdminIdempotencyService(claims),mock(PrivilegedAuditService.class));
    var result=subject.create("admin","key",new ServiceCatalogApplicationService.ServiceCommand(" General   Consultation ","  Description  ",30,1250,"lkr",false));
    assertThat(result.normalizedName()).isEqualTo("general consultation");
    assertThat(result.name()).isEqualTo("General   Consultation");
    assertThat(result.description()).isEqualTo("Description");
    assertThat(result.priceMinor()).isEqualTo(1250);
    assertThat(result.currency()).isEqualTo("LKR");
    assertThat(result.active()).isFalse();
  }
}
