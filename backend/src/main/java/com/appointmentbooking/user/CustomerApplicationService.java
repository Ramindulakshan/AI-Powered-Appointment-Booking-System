package com.appointmentbooking.user;

import com.appointmentbooking.appointment.AppointmentCountRepository;
import com.appointmentbooking.audit.PrivilegedAuditService;
import com.appointmentbooking.auth.AccountInvitationDelivery;
import com.appointmentbooking.auth.AccountProvisioningService;
import com.appointmentbooking.shared.AdminIdempotencyService;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
class CustomerApplicationService {
  private final UserRepository users;
  private final AppointmentCountRepository appointmentCounts;
  private final AccountProvisioningService accounts;
  private final AdminIdempotencyService idempotency;
  private final PrivilegedAuditService audit;

  CustomerApplicationService(UserRepository users, AppointmentCountRepository appointmentCounts,
      AccountProvisioningService accounts, AdminIdempotencyService idempotency, PrivilegedAuditService audit) {
    this.users = users;
    this.appointmentCounts = appointmentCounts;
    this.accounts = accounts;
    this.idempotency = idempotency;
    this.audit = audit;
  }

  CreatedCustomer create(String actorId, String key, CustomerCommand command) {
    return idempotency.execute(actorId, "CREATE_CUSTOMER", key, command.canonical(),
        () -> createOnce(actorId, command), result -> result.user().id(), this::loadCreated);
  }

  Page<CustomerView> list(int page, int size) {
    var customerPage = users.findByRolesContaining(UserAccount.Role.CUSTOMER,
        PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("fullName")));
    var counts = appointmentCounts.countByCustomerIds(customerPage.getContent().stream().map(UserAccount::id).toList());
    return customerPage.map(user -> view(user, counts.getOrDefault(user.id(), 0L)));
  }

  private CreatedCustomer createOnce(String actorId, CustomerCommand command) {
    try {
      var provisioned = accounts.provision(command.email(), command.fullName(), command.phone(), UserAccount.Role.CUSTOMER);
      audit.record(actorId, "CUSTOMER_CREATED", "CUSTOMER", provisioned.user().id(), "SUCCESS");
      audit.record(actorId, "CUSTOMER_INVITATION_" + provisioned.deliveryStatus().name(), "CUSTOMER", provisioned.user().id(), "SUCCESS");
      return new CreatedCustomer(provisioned.user(), provisioned.deliveryStatus());
    } catch (RuntimeException failure) {
      audit.record(actorId, "CUSTOMER_CREATE_FAILED", "CUSTOMER", "unassigned", "FAILED");
      throw failure;
    }
  }

  private CreatedCustomer loadCreated(String id) {
    var user = accounts.require(id);
    return new CreatedCustomer(user, accounts.deliveryStatusFor(id));
  }

  CustomerView view(UserAccount user) {
    return view(user, appointmentCounts.countByCustomerIds(java.util.List.of(user.id())).getOrDefault(user.id(), 0L));
  }

  private CustomerView view(UserAccount user, long appointmentCount) { return new CustomerView(user.id(), user.email(), user.fullName(), user.phone(), user.active(), appointmentCount); }

  record CustomerCommand(String email, String fullName, String phone) {
    String canonical() {
      return email.trim().toLowerCase(Locale.ROOT) + "|" + fullName.trim() + "|" + (phone == null || phone.isBlank() ? "" : phone.trim());
    }
  }
  record CreatedCustomer(UserAccount user, AccountInvitationDelivery.DeliveryStatus invitationStatus) {}
  record CustomerView(String id, String email, String fullName, String phone, boolean active, long appointmentCount) {}
}
