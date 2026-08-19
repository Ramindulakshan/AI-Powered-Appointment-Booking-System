package com.appointmentbooking.staff;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StaffController {
  private final StaffRepository repo;
  private final StaffApplicationService application;

  StaffController(StaffRepository repo, StaffApplicationService application) {
    this.repo = repo;
    this.application = application;
  }

  @GetMapping("/api/v1/staff")
  List<StaffView> publicList(@RequestParam(required = false) String serviceId) {
    return (serviceId == null ? repo.findByActiveTrue() : repo.findByServiceIdsContainingAndActiveTrue(serviceId))
        .stream().map(StaffView::from).toList();
  }

  @GetMapping("/api/v1/admin/staff")
  Page<AdminStaffView> all(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return repo.findAllByOrderByDisplayNameAsc(PageRequest.of(page, Math.min(Math.max(size, 1), 100)))
        .map(AdminStaffView::from);
  }

  @PostMapping("/api/v1/admin/staff")
  @ResponseStatus(HttpStatus.CREATED)
  CreatedStaffView create(Authentication authentication, @RequestHeader("Idempotency-Key") String key,
      @Valid @RequestBody CreateStaffRequest request) {
    return CreatedStaffView.from(application.create(authentication.getName(), key, request.command()));
  }

  @PutMapping("/api/v1/admin/staff/{id}")
  AdminStaffView update(Authentication authentication, @PathVariable String id,
      @Valid @RequestBody UpdateStaffRequest request) {
    return AdminStaffView.from(application.update(authentication.getName(), id, request.command()));
  }

  record CreateStaffRequest(
      @Email @NotBlank String email,
      @NotBlank @Size(max = 100) String fullName,
      @Size(max = 30) String phone,
      @NotEmpty Set<@NotBlank String> serviceIds,
      @NotBlank String zoneId,
      @NotEmpty Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule,
      boolean active) {
    StaffApplicationService.StaffCommand command() {
      return new StaffApplicationService.StaffCommand(email, fullName, phone, serviceIds, zoneId, weeklySchedule, active);
    }
  }

  record UpdateStaffRequest(
      @NotBlank @Size(max = 100) String displayName,
      @NotEmpty Set<@NotBlank String> serviceIds,
      @NotBlank String zoneId,
      @NotEmpty Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule,
      boolean active) {
    StaffApplicationService.StaffUpdateCommand command() {
      return new StaffApplicationService.StaffUpdateCommand(displayName, serviceIds, zoneId, weeklySchedule, active);
    }
  }

  record StaffView(String id, String displayName, Set<String> serviceIds, String zoneId) {
    static StaffView from(StaffProfile profile) {
      return new StaffView(profile.id(), profile.displayName(), profile.serviceIds(), profile.zoneId());
    }
  }

  record AdminStaffView(String id, String userId, String displayName, Set<String> serviceIds, String zoneId,
                        Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule, boolean active) {
    static AdminStaffView from(StaffProfile profile) {
      return new AdminStaffView(profile.id(), profile.userId(), profile.displayName(), profile.serviceIds(),
          profile.zoneId(), profile.weeklySchedule(), profile.active());
    }
  }

  record CreatedStaffView(String id, String userId, String email, String displayName, Set<String> serviceIds,
                          String zoneId, Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule,
                          boolean active, String invitationStatus) {
    static CreatedStaffView from(StaffApplicationService.CreatedStaff created) {
      var profile = created.profile();
      return new CreatedStaffView(profile.id(), profile.userId(), created.email(), profile.displayName(),
          profile.serviceIds(), profile.zoneId(), profile.weeklySchedule(), profile.active(),
          created.invitationStatus().name());
    }
  }
}
