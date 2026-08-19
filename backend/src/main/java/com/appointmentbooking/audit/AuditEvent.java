package com.appointmentbooking.audit;

import java.time.Instant;
import java.util.Map;
import org.slf4j.MDC;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("audit_events")
public record AuditEvent(@Id String id, String actorId, String action, String resourceType, String resourceId,
                         Map<String, String> details, String correlationId, Instant occurredAt) {
  public AuditEvent(String id, String actorId, String action, String resourceType, String resourceId,
      Map<String, String> details, Instant occurredAt) {
    this(id, actorId, action, resourceType, resourceId, details,
        MDC.get("traceId") == null ? "unavailable" : MDC.get("traceId"), occurredAt);
  }
}
