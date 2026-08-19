package com.appointmentbooking.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AdminIdempotencyServiceTest {
  @Test void replaysCompletedRequestWithoutRunningMutationAgain() {
    var repository = mock(AdminIdempotencyRepository.class);
    var existing = new AdminIdempotencyRecord("claim", "admin", "CREATE_SERVICE", "key", hash("payload"),
        AdminIdempotencyRecord.State.COMPLETE, "service-1", Instant.now(), Instant.now().plusSeconds(60));
    when(repository.insert(any(AdminIdempotencyRecord.class))).thenThrow(new org.springframework.dao.DuplicateKeyException("duplicate"));
    when(repository.findByActorIdAndOperationAndKey("admin", "CREATE_SERVICE", "key")).thenReturn(Optional.of(existing));
    var subject = new AdminIdempotencyService(repository);
    var replayed = subject.execute("admin", "CREATE_SERVICE", "key", "payload",
        () -> { throw new AssertionError("mutation should not run"); }, value -> value, id -> "loaded-" + id);
    assertThat(replayed).isEqualTo("loaded-service-1");
  }

  @Test void rejectsKeyReuseForDifferentPayload() {
    var repository = mock(AdminIdempotencyRepository.class);
    var existing = new AdminIdempotencyRecord("claim", "admin", "CREATE_SERVICE", "key", "different",
        AdminIdempotencyRecord.State.COMPLETE, "service-1", Instant.now(), Instant.now().plusSeconds(60));
    when(repository.insert(any(AdminIdempotencyRecord.class))).thenThrow(new org.springframework.dao.DuplicateKeyException("duplicate"));
    when(repository.findByActorIdAndOperationAndKey("admin", "CREATE_SERVICE", "key")).thenReturn(Optional.of(existing));
    var subject = new AdminIdempotencyService(repository);
    assertThatThrownBy(() -> subject.execute("admin", "CREATE_SERVICE", "key", "payload",
        () -> "created", value -> value, id -> id)).isInstanceOf(ApiException.class)
        .hasMessageContaining("different request");
  }

  private static String hash(String value) {
    try {
      return java.util.Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
          .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new IllegalStateException(exception);
    }
  }
}
