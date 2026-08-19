package com.appointmentbooking.shared;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminIdempotencyService {
  private final AdminIdempotencyRepository records;

  public AdminIdempotencyService(AdminIdempotencyRepository records) { this.records = records; }

  public <T> T execute(
      String actorId,
      String operation,
      String key,
      String canonicalPayload,
      Supplier<T> action,
      Function<T, String> idExtractor,
      Function<String, T> loader) {
    if (key == null || key.isBlank() || key.length() > 200) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "IDEMPOTENCY_KEY_REQUIRED", "A valid Idempotency-Key is required");
    }
    String payloadHash = hash(canonicalPayload);
    var now = Instant.now();
    var claim = new AdminIdempotencyRecord(null, actorId, operation, key, payloadHash,
        AdminIdempotencyRecord.State.PENDING, null, now, now.plus(Duration.ofHours(24)));
    try {
      claim = records.insert(claim);
    } catch (DuplicateKeyException duplicate) {
      var existing = records.findByActorIdAndOperationAndKey(actorId, operation, key)
          .orElseThrow(() -> duplicate);
      if (!existing.payloadHash().equals(payloadHash)) {
        throw new ApiException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED", "Idempotency-Key was already used for a different request");
      }
      if (existing.state() == AdminIdempotencyRecord.State.COMPLETE && existing.resourceId() != null) {
        return loader.apply(existing.resourceId());
      }
      throw new ApiException(HttpStatus.CONFLICT, "REQUEST_IN_PROGRESS", "The original request is still being processed");
    }
    try {
      T result = action.get();
      records.save(new AdminIdempotencyRecord(claim.id(), claim.actorId(), claim.operation(), claim.key(),
          claim.payloadHash(), AdminIdempotencyRecord.State.COMPLETE, idExtractor.apply(result), claim.createdAt(), claim.expiresAt()));
      return result;
    } catch (RuntimeException failure) {
      records.deleteById(claim.id());
      throw failure;
    }
  }

  private String hash(String value) {
    try {
      return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256")
          .digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new IllegalStateException(exception);
    }
  }
}
