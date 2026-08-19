package com.appointmentbooking.servicecatalog;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
public class ServiceController {
 private final BookableServiceRepository repo;private final ServiceCatalogApplicationService application; ServiceController(BookableServiceRepository repo,ServiceCatalogApplicationService application){this.repo=repo;this.application=application;}
 @GetMapping("/api/v1/services") List<ServiceView> list(){return repo.findByActiveTrueOrderByNameAsc().stream().map(ServiceView::from).toList();}
 @GetMapping("/api/v1/admin/services") Page<ServiceView> all(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return repo.findAllByOrderByNameAsc(PageRequest.of(page,Math.min(Math.max(size,1),100))).map(ServiceView::from);}
 @PostMapping("/api/v1/admin/services") @ResponseStatus(HttpStatus.CREATED) ServiceView create(Authentication authentication,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody ServiceRequest r){return ServiceView.from(application.create(authentication.getName(),key,r.command()));}
 @PutMapping("/api/v1/admin/services/{id}") ServiceView update(Authentication authentication,@PathVariable String id,@Valid @RequestBody ServiceRequest r){return ServiceView.from(application.update(authentication.getName(),id,r.command()));}
 record ServiceRequest(@NotBlank @Size(max=120) String name,@Size(max=1000) String description,@Min(5) @Max(480) int durationMinutes,@PositiveOrZero long priceMinor,@NotBlank @Pattern(regexp="[A-Z]{3}") String currency,boolean active){ServiceCatalogApplicationService.ServiceCommand command(){return new ServiceCatalogApplicationService.ServiceCommand(name,description,durationMinutes,priceMinor,currency,active);}}
 record ServiceView(String id,String name,String description,int durationMinutes,long priceMinor,String currency,boolean active,java.time.Instant createdAt,java.time.Instant updatedAt){static ServiceView from(BookableService service){return new ServiceView(service.id(),service.name(),service.description(),service.durationMinutes(),service.priceMinor(),service.currency(),service.active(),service.createdAt(),service.updatedAt());}}
}
