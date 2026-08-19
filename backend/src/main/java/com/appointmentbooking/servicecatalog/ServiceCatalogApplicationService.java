package com.appointmentbooking.servicecatalog;

import com.appointmentbooking.audit.PrivilegedAuditService;
import com.appointmentbooking.shared.AdminIdempotencyService;
import com.appointmentbooking.shared.ApiException;
import java.time.Instant;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
class ServiceCatalogApplicationService {
  private final BookableServiceRepository services;
  private final AdminIdempotencyService idempotency;
  private final PrivilegedAuditService audit;

  ServiceCatalogApplicationService(BookableServiceRepository services, AdminIdempotencyService idempotency,
      PrivilegedAuditService audit) {
    this.services = services;
    this.idempotency = idempotency;
    this.audit = audit;
  }

  BookableService create(String actorId, String key, ServiceCommand command) {
    return idempotency.execute(actorId, "CREATE_SERVICE", key, command.canonical(),
        () -> createOnce(actorId, command), BookableService::id, this::require);
  }

  BookableService update(String actorId, String id, ServiceCommand command) {
    var old = require(id);
    String normalizedName = normalizeName(command.name());
    String currency = normalizeCurrency(command.currency());
    services.findByNormalizedName(normalizedName).or(() -> services.findByNameIgnoreCase(command.name().trim())).filter(found -> !found.id().equals(id)).ifPresent(found -> {
      throw new ApiException(HttpStatus.CONFLICT, "SERVICE_NAME_EXISTS", "A service with this name already exists");
    });
    try {
      var updated = services.save(new BookableService(id, normalizedName, command.name().trim(), normalizeDescription(command.description()),
          command.durationMinutes(), command.priceMinor(), currency, command.active(),
          old.createdAt(), Instant.now(), old.version()));
      audit.record(actorId, "SERVICE_UPDATED", "SERVICE", id, "SUCCESS");
      return updated;
    } catch (RuntimeException failure) {
      audit.record(actorId, "SERVICE_UPDATE_FAILED", "SERVICE", id, "FAILED");
      throw failure;
    }
  }

  BookableService require(String id) {
    return services.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SERVICE_NOT_FOUND", "Service was not found"));
  }

  private BookableService createOnce(String actorId, ServiceCommand command) {
    String normalizedName = normalizeName(command.name());
    String currency = normalizeCurrency(command.currency());
    if (services.findByNormalizedName(normalizedName).or(() -> services.findByNameIgnoreCase(command.name().trim())).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "SERVICE_NAME_EXISTS", "A service with this name already exists");
    }
    var now = Instant.now();
    try {
      var created = services.save(new BookableService(null, normalizedName, command.name().trim(), normalizeDescription(command.description()),
          command.durationMinutes(), command.priceMinor(), currency, command.active(), now, now, null));
      audit.record(actorId, "SERVICE_CREATED", "SERVICE", created.id(), "SUCCESS");
      return created;
    } catch (DuplicateKeyException duplicate) {
      audit.record(actorId, "SERVICE_CREATE_FAILED", "SERVICE", "unassigned", "FAILED");
      throw new ApiException(HttpStatus.CONFLICT, "SERVICE_NAME_EXISTS", "A service with this name already exists");
    } catch (RuntimeException failure) {
      audit.record(actorId, "SERVICE_CREATE_FAILED", "SERVICE", "unassigned", "FAILED");
      throw failure;
    }
  }

  private String normalizeName(String value) { return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT); }
  private String normalizeDescription(String value) { return value == null || value.isBlank() ? null : value.trim(); }
  private String normalizeCurrency(String value) {
    try { return java.util.Currency.getInstance(value.toUpperCase(Locale.ROOT)).getCurrencyCode(); }
    catch (RuntimeException invalid) { throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CURRENCY", "Currency must be a supported ISO 4217 code"); }
  }

  record ServiceCommand(String name, String description, int durationMinutes, long priceMinor, String currency, boolean active) {
    String canonical() { return name.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT) + "|" + (description == null || description.isBlank() ? "" : description.trim()) + "|" + durationMinutes + "|" + priceMinor + "|" + currency.toUpperCase(Locale.ROOT) + "|" + active; }
  }
}
