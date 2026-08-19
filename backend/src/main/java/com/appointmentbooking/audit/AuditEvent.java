package com.appointmentbooking.audit;
import java.time.Instant;import java.util.Map;import org.springframework.data.annotation.Id;import org.springframework.data.mongodb.core.mapping.Document;
@Document("audit_events") public record AuditEvent(@Id String id,String actorId,String action,String resourceType,String resourceId,Map<String,String> details,Instant occurredAt){}
