package com.appointmentbooking.availability;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.List;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;
@RestController
public class AvailabilityController{
 private final AvailabilityService service;private final AvailabilityExceptionRepository exceptions;AvailabilityController(AvailabilityService s,AvailabilityExceptionRepository e){service=s;exceptions=e;}
 @GetMapping("/api/v1/availability") List<AvailabilityService.Slot> find(@RequestParam String serviceId,@RequestParam LocalDate date,@RequestParam(required=false) String staffId){return service.find(serviceId,date,staffId);}
 @PostMapping("/api/v1/admin/availability/exceptions") @ResponseStatus(HttpStatus.CREATED) AvailabilityException exception(@Valid @RequestBody ExceptionRequest r){if(!r.endTime().isAfter(r.startTime()))throw new IllegalArgumentException("endTime must be after startTime");return exceptions.save(new AvailabilityException(null,r.staffId(),r.startTime(),r.endTime(),r.reason()));}
 record ExceptionRequest(@NotBlank String staffId,@NotNull Instant startTime,@NotNull Instant endTime,@Size(max=300) String reason){}
}
