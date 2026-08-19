package com.appointmentbooking.auth;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document("refresh_tokens")
public record RefreshToken(@Id String id, @Indexed(unique=true) String tokenHash, String userId, Instant expiresAt, Instant revokedAt) {}
