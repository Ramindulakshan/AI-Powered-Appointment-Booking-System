package com.appointmentbooking.auth;

import com.appointmentbooking.shared.ApiException;
import com.appointmentbooking.user.UserAccount;
import com.appointmentbooking.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountProvisioningService {
  private final UserRepository users;
  private final AccountInvitationRepository invitations;
  private final AccountInvitationDelivery delivery;
  private final PasswordEncoder passwords;
  private final SecureRandom random = new SecureRandom();

  AccountProvisioningService(UserRepository users, AccountInvitationRepository invitations,
      AccountInvitationDelivery delivery, PasswordEncoder passwords) {
    this.users = users;
    this.invitations = invitations;
    this.delivery = delivery;
    this.passwords = passwords;
  }

  public ProvisionedAccount provision(String email, String fullName, String phone, UserAccount.Role role) {
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    var existing = users.findByEmailIgnoreCase(normalizedEmail);
    if (existing.isPresent()) {
      var user = existing.get();
      if (user.active() || !user.roles().equals(Set.of(role))) {
        throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "An account with this email already exists");
      }
      var invitation = invitations.findFirstByUserIdAndUsedAtIsNullOrderByCreatedAtDesc(user.id());
      return invitation.map(value -> new ProvisionedAccount(user, value.deliveryStatus())).orElseGet(() -> invite(user));
    }

    var now = Instant.now();
    UserAccount user;
    try {
      user = users.save(new UserAccount(null, normalizedEmail, passwords.encode(randomToken()),
          fullName.trim(), normalizePhone(phone), Set.of(role), false, now, now, null));
    } catch (DuplicateKeyException duplicate) {
      throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "An account with this email already exists");
    }

    return invite(user);
  }

  private ProvisionedAccount invite(UserAccount user) {
    var now = Instant.now();
    String rawToken = randomToken();
    var invitation = invitations.save(new AccountInvitation(null, hash(rawToken), user.id(),
        now.plus(Duration.ofHours(24)), null, AccountInvitationDelivery.DeliveryStatus.NOT_CONFIGURED, now, null));
    AccountInvitationDelivery.DeliveryStatus status;
    try {
      status = delivery.send(user.email(), rawToken);
    } catch (RuntimeException failure) {
      status = AccountInvitationDelivery.DeliveryStatus.FAILED;
    }
    invitations.save(new AccountInvitation(invitation.id(), invitation.tokenHash(), invitation.userId(),
        invitation.expiresAt(), invitation.usedAt(), status, invitation.createdAt(), invitation.version()));
    return new ProvisionedAccount(user, status);
  }

  public void activate(String rawToken, String password) {
    var invitation = invitations.findByTokenHash(hash(rawToken))
        .filter(value -> value.usedAt() == null && value.expiresAt().isAfter(Instant.now()))
        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INVITATION", "Invitation is invalid or expired"));
    var user = users.findById(invitation.userId())
        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INVITATION", "Invitation is invalid or expired"));
    var now = Instant.now();
    users.save(new UserAccount(user.id(), user.email(), passwords.encode(password), user.fullName(), user.phone(),
        user.roles(), true, user.createdAt(), now, user.version()));
    invitations.save(new AccountInvitation(invitation.id(), invitation.tokenHash(), invitation.userId(),
        invitation.expiresAt(), now, invitation.deliveryStatus(), invitation.createdAt(), invitation.version()));
  }

  public UserAccount require(String id) {
    return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User was not found"));
  }

  public AccountInvitationDelivery.DeliveryStatus deliveryStatusFor(String userId) {
    return invitations.findFirstByUserIdAndUsedAtIsNullOrderByCreatedAtDesc(userId)
        .map(AccountInvitation::deliveryStatus).orElse(AccountInvitationDelivery.DeliveryStatus.NOT_CONFIGURED);
  }

  private String normalizePhone(String phone) { return phone == null || phone.isBlank() ? null : phone.trim(); }
  private String randomToken() { byte[] value = new byte[48]; random.nextBytes(value); return Base64.getUrlEncoder().withoutPadding().encodeToString(value); }
  private String hash(String value) {
    try {
      return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new IllegalStateException(exception);
    }
  }

  public record ProvisionedAccount(UserAccount user, AccountInvitationDelivery.DeliveryStatus deliveryStatus) {}
}
