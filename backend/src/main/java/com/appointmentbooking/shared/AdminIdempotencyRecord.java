package com.appointmentbooking.shared;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("admin_idempotency")
@CompoundIndex(name = "admin_idempotency_unique", def = "{'actorId':1,'operation':1,'key':1}", unique = true)
public record AdminIdempotencyRecord(
    @Id String id,
    String actorId,
    String operation,
    String key,
    String payloadHash,
    State state,
    String resourceId,
    Instant createdAt,
    @Indexed(expireAfter = "0s") Instant expiresAt) {
  public enum State { PENDING, COMPLETE }
}
