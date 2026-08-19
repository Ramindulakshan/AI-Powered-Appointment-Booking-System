package com.appointmentbooking.auth;
import java.time.Instant;import org.springframework.data.annotation.Id;import org.springframework.data.mongodb.core.index.Indexed;import org.springframework.data.mongodb.core.mapping.Document;
@Document("password_reset_tokens") public record PasswordResetToken(@Id String id,@Indexed(unique=true) String tokenHash,String userId,@Indexed(expireAfter="0s") Instant expiresAt,Instant usedAt){}
