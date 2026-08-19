package com.appointmentbooking.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.appointmentbooking.user.UserAccount;
import com.appointmentbooking.user.UserRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

class AccountProvisioningServiceTest {
  @Test void provisionsInactiveRoleAccountAndPersistsOnlyInvitationHash() {
    var users = mock(UserRepository.class);
    var invitations = mock(AccountInvitationRepository.class);
    var delivery = mock(AccountInvitationDelivery.class);
    var passwords = mock(PasswordEncoder.class);
    when(users.findByEmailIgnoreCase("staff@example.com")).thenReturn(Optional.empty());
    when(passwords.encode(any())).thenReturn("encoded-secret");
    when(users.save(any())).thenAnswer(invocation -> {var value=(UserAccount)invocation.getArgument(0);return new UserAccount("user-1",value.email(),value.passwordHash(),value.fullName(),value.phone(),value.roles(),value.active(),value.createdAt(),value.updatedAt(),0L);});
    when(invitations.save(any())).thenAnswer(invocation -> {var value=(AccountInvitation)invocation.getArgument(0);return new AccountInvitation(value.id()==null?"invite-1":value.id(),value.tokenHash(),value.userId(),value.expiresAt(),value.usedAt(),value.deliveryStatus(),value.createdAt(),value.version()==null?0L:value.version()+1);});
    when(delivery.send(any(),any())).thenReturn(AccountInvitationDelivery.DeliveryStatus.SENT);
    var result = new AccountProvisioningService(users,invitations,delivery,passwords)
        .provision(" Staff@Example.com ","Staff Member"," +94 11 ",UserAccount.Role.STAFF);
    assertThat(result.user().email()).isEqualTo("staff@example.com");
    assertThat(result.user().roles()).isEqualTo(Set.of(UserAccount.Role.STAFF));
    assertThat(result.user().active()).isFalse();
    assertThat(result.deliveryStatus()).isEqualTo(AccountInvitationDelivery.DeliveryStatus.SENT);
    var invitationCaptor=ArgumentCaptor.forClass(AccountInvitation.class);verify(invitations,org.mockito.Mockito.atLeastOnce()).save(invitationCaptor.capture());
    var tokenCaptor=ArgumentCaptor.forClass(String.class);verify(delivery).send(org.mockito.ArgumentMatchers.eq("staff@example.com"),tokenCaptor.capture());
    assertThat(invitationCaptor.getAllValues().getFirst().tokenHash()).isNotEqualTo(tokenCaptor.getValue());
  }
}
