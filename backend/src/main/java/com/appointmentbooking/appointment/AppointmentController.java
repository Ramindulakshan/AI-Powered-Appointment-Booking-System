package com.appointmentbooking.appointment;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.Instant;import java.util.List;import org.springframework.http.HttpStatus;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController
public class AppointmentController{
 private final AppointmentService service;AppointmentController(AppointmentService s){service=s;}
 @PostMapping("/api/v1/appointments") @ResponseStatus(HttpStatus.CREATED) AppointmentView book(Authentication a,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody BookingRequest r){return AppointmentView.from(service.book(a.getName(),r.serviceId(),r.staffId(),r.startTime(),r.notes(),key));}
 @GetMapping("/api/v1/appointments/me") List<AppointmentView> mine(Authentication a){return service.mine(a.getName()).stream().map(AppointmentView::from).toList();}
 @GetMapping("/api/v1/appointments/{id}") AppointmentView one(Authentication a,@PathVariable String id){return AppointmentView.from(service.getAuthorized(a.getName(),id,isPrivileged(a)));}
 @PatchMapping("/api/v1/appointments/{id}/cancel") AppointmentView cancel(Authentication a,@PathVariable String id){return AppointmentView.from(service.cancel(a.getName(),id,isPrivileged(a)));}
 @PatchMapping("/api/v1/appointments/{id}/reschedule") AppointmentView reschedule(Authentication a,@PathVariable String id,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody RescheduleRequest r){return AppointmentView.from(service.reschedule(a.getName(),id,r.startTime(),key,isPrivileged(a)));}
 @GetMapping("/api/v1/admin/appointments") List<AppointmentView> all(){return service.all().stream().map(AppointmentView::from).toList();}
 @PatchMapping("/api/v1/admin/appointments/{id}/cancel") AppointmentView adminCancel(Authentication a,@PathVariable String id){return AppointmentView.from(service.cancel(a.getName(),id,true));}
 private boolean isPrivileged(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));}
 record BookingRequest(@NotBlank String serviceId,@NotBlank String staffId,@NotNull @Future Instant startTime,@Size(max=1000) String notes){}
 record RescheduleRequest(@NotNull @Future Instant startTime){}
}
