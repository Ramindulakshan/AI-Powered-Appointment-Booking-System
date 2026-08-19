package com.appointmentbooking.auth;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

interface AccountInvitationRepository extends MongoRepository<AccountInvitation, String> {
  Optional<AccountInvitation> findByTokenHash(String tokenHash);
  Optional<AccountInvitation> findFirstByUserIdAndUsedAtIsNullOrderByCreatedAtDesc(String userId);
}
