package com.appointmentbooking.staff;

import com.appointmentbooking.audit.PrivilegedAuditService;
import com.appointmentbooking.auth.AccountInvitationDelivery;
import com.appointmentbooking.auth.AccountProvisioningService;
import com.appointmentbooking.servicecatalog.BookableServiceRepository;
import com.appointmentbooking.shared.AdminIdempotencyService;
import com.appointmentbooking.shared.ApiException;
import com.appointmentbooking.user.UserAccount;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
class StaffApplicationService {
  private final StaffRepository staff;
  private final BookableServiceRepository services;
  private final AccountProvisioningService accounts;
  private final AdminIdempotencyService idempotency;
  private final PrivilegedAuditService audit;

  StaffApplicationService(StaffRepository staff, BookableServiceRepository services,
      AccountProvisioningService accounts, AdminIdempotencyService idempotency, PrivilegedAuditService audit) {
    this.staff = staff;
    this.services = services;
    this.accounts = accounts;
    this.idempotency = idempotency;
    this.audit = audit;
  }

  CreatedStaff create(String actorId, String key, StaffCommand command) {
    validate(command);
    return idempotency.execute(actorId, "CREATE_STAFF", key, command.canonical(),
        () -> createOnce(actorId, command), result -> result.profile().id(), this::loadCreated);
  }

  StaffProfile update(String actorId, String id, StaffUpdateCommand command) {
    validateAssignments(command.serviceIds(), command.zoneId(), command.weeklySchedule());
    var old = require(id);
    try {
      var updated = staff.save(new StaffProfile(old.id(), old.userId(), command.displayName().trim(),
          Set.copyOf(command.serviceIds()), command.zoneId(), copySchedule(command.weeklySchedule()), command.active(),
          old.createdAt(), Instant.now(), old.version()));
      audit.record(actorId, "STAFF_UPDATED", "STAFF", id, "SUCCESS");
      return updated;
    } catch (RuntimeException failure) {
      audit.record(actorId, "STAFF_UPDATE_FAILED", "STAFF", id, "FAILED");
      throw failure;
    }
  }

  StaffProfile require(String id) {
    return staff.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STAFF_NOT_FOUND", "Staff member was not found"));
  }

  private CreatedStaff createOnce(String actorId, StaffCommand command) {
    try {
      var provisioned = accounts.provision(command.email(), command.fullName(), command.phone(), UserAccount.Role.STAFF);
      var existing = staff.findByUserId(provisioned.user().id());
      StaffProfile profile;
      if (existing.isPresent()) {
        profile = existing.get();
      } else {
        var now = Instant.now();
        profile = staff.save(new StaffProfile(null, provisioned.user().id(), command.fullName().trim(),
            Set.copyOf(command.serviceIds()), command.zoneId(), copySchedule(command.weeklySchedule()), command.active(),
            now, now, null));
      }
      audit.record(actorId, "STAFF_CREATED", "STAFF", profile.id(), "SUCCESS");
      audit.record(actorId, "STAFF_INVITATION_" + provisioned.deliveryStatus().name(), "STAFF", profile.id(), "SUCCESS");
      return new CreatedStaff(profile, provisioned.user().email(), provisioned.deliveryStatus());
    } catch (RuntimeException failure) {
      audit.record(actorId, "STAFF_CREATE_FAILED", "STAFF", "unassigned", "FAILED");
      throw failure;
    }
  }

  private CreatedStaff loadCreated(String profileId) {
    var profile = require(profileId);
    var user = accounts.require(profile.userId());
    return new CreatedStaff(profile, user.email(), accounts.deliveryStatusFor(user.id()));
  }

  private void validate(StaffCommand command) {
    validateAssignments(command.serviceIds(), command.zoneId(), command.weeklySchedule());
  }

  private void validateAssignments(Set<String> serviceIds, String zoneId,
      Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> schedule) {
    try { ZoneId.of(zoneId); } catch (RuntimeException invalid) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TIME_ZONE", "Time zone must be a valid IANA identifier");
    }
    var found = services.findAllById(serviceIds);
    var activeIds = found.stream().filter(value -> value.active()).map(value -> value.id()).collect(Collectors.toSet());
    if (activeIds.size() != serviceIds.size()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SERVICE_ASSIGNMENT", "Every assigned service must exist and be active");
    }
    if (schedule == null || schedule.isEmpty() || schedule.values().stream().allMatch(periods -> periods == null || periods.isEmpty())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SCHEDULE", "At least one working period is required");
    }
    schedule.forEach((day, periods) -> {
      if (day == null || periods == null || periods.isEmpty()) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SCHEDULE", "Enabled days require at least one working period");
      }
      if (periods.stream().anyMatch(java.util.Objects::isNull)) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SCHEDULE", "Working periods must include start and end times");
      }
      var ordered = new ArrayList<>(periods);
      ordered.sort(Comparator.comparing(StaffProfile.WorkingPeriod::start));
      for (int index = 0; index < ordered.size(); index++) {
        var period = ordered.get(index);
        if (period.start() == null || period.end() == null || !period.end().isAfter(period.start())) {
          throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SCHEDULE", "Working-period end times must be after start times");
        }
        if (index > 0 && ordered.get(index - 1).end().isAfter(period.start())) {
          throw new ApiException(HttpStatus.BAD_REQUEST, "OVERLAPPING_SCHEDULE", "Working periods may not overlap");
        }
      }
    });
  }

  private Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> copySchedule(Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> source) {
    var result = new EnumMap<DayOfWeek, List<StaffProfile.WorkingPeriod>>(DayOfWeek.class);
    source.forEach((day, periods) -> result.put(day, List.copyOf(periods)));
    return result;
  }

  record CreatedStaff(StaffProfile profile, String email, AccountInvitationDelivery.DeliveryStatus invitationStatus) {}
  record StaffUpdateCommand(String displayName, Set<String> serviceIds, String zoneId,
                            Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule, boolean active) {}
  record StaffCommand(String email, String fullName, String phone, Set<String> serviceIds, String zoneId,
                      Map<DayOfWeek, List<StaffProfile.WorkingPeriod>> weeklySchedule, boolean active) {
    String canonical() {
      String services = serviceIds.stream().sorted().collect(Collectors.joining(","));
      String schedule = weeklySchedule.entrySet().stream().sorted(Map.Entry.comparingByKey())
          .map(entry -> entry.getKey() + ":" + entry.getValue()).collect(Collectors.joining(";"));
      return email.trim().toLowerCase(java.util.Locale.ROOT) + "|" + fullName.trim() + "|" + (phone == null || phone.isBlank() ? "" : phone.trim())
          + "|" + services + "|" + zoneId + "|" + schedule + "|" + active;
    }
  }
}
