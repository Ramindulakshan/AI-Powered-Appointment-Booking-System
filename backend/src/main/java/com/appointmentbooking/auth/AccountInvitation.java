package com.appointmentbooking.auth;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("account_invitations")
public record AccountInvitation(
    @Id String id,
    @Indexed(unique = true) String tokenHash,
    @Indexed String userId,
    @Indexed(expireAfter = "0s") Instant expiresAt,
    Instant usedAt,
    AccountInvitationDelivery.DeliveryStatus deliveryStatus,
    Instant createdAt,
    @Version Long version) {}
