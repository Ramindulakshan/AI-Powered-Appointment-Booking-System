package com.appointmentbooking.audit;

import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PrivilegedAuditService {
  private final AuditRepository audit;

  PrivilegedAuditService(AuditRepository audit) { this.audit = audit; }

  public void record(String actorId, String action, String resourceType, String resourceId, String outcome) {
    try {
      audit.save(new AuditEvent(null, actorId, action, resourceType, resourceId,
          Map.of("outcome", outcome), Instant.now()));
    } catch (RuntimeException ignored) {
      // The primary mutation remains authoritative when the audit transport is unavailable.
    }
  }
}
