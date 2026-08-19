package com.appointmentbooking.servicecatalog;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
public class ServiceController {
 private final BookableServiceRepository repo; ServiceController(BookableServiceRepository repo){this.repo=repo;}
 @GetMapping("/api/v1/services") List<BookableService> list(){return repo.findByActiveTrueOrderByNameAsc();}
 @GetMapping("/api/v1/admin/services") List<BookableService> all(){return repo.findAll();}
 @PostMapping("/api/v1/admin/services") @ResponseStatus(HttpStatus.CREATED) BookableService create(@Valid @RequestBody ServiceRequest r){var now=Instant.now();return repo.save(new BookableService(null,r.name(),r.description(),r.durationMinutes(),r.priceMinor(),r.currency(),true,now,now));}
 @PutMapping("/api/v1/admin/services/{id}") BookableService update(@PathVariable String id,@Valid @RequestBody ServiceRequest r){var old=repo.findById(id).orElseThrow();return repo.save(new BookableService(id,r.name(),r.description(),r.durationMinutes(),r.priceMinor(),r.currency(),r.active(),old.createdAt(),Instant.now()));}
 record ServiceRequest(@NotBlank @Size(max=120) String name,@Size(max=1000) String description,@Min(5) @Max(480) int durationMinutes,@PositiveOrZero long priceMinor,@Pattern(regexp="[A-Z]{3}") String currency,boolean active){}
}
