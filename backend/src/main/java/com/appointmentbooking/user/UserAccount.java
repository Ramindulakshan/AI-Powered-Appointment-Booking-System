package com.appointmentbooking.user;

import java.time.Instant;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public record UserAccount(@Id String id, @Indexed(unique=true) String email, String passwordHash, String fullName,
                          String phone, Set<Role> roles, boolean active, Instant createdAt, Instant updatedAt,
                          @Version Long version) {
  public enum Role { ADMIN, STAFF, CUSTOMER }
}
