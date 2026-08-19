package com.appointmentbooking.shared;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdminIdempotencyRepository extends MongoRepository<AdminIdempotencyRecord, String> {
  Optional<AdminIdempotencyRecord> findByActorIdAndOperationAndKey(String actorId, String operation, String key);
}
