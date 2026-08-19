package com.appointmentbooking.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/customers")
public class CustomerAdminController {
  private final CustomerApplicationService application;

  CustomerAdminController(CustomerApplicationService application) { this.application = application; }

  @GetMapping
  Page<CustomerApplicationService.CustomerView> list(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return application.list(page, size);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  CreatedCustomerView create(Authentication authentication, @RequestHeader("Idempotency-Key") String key,
      @Valid @RequestBody CreateCustomerRequest request) {
    var created = application.create(authentication.getName(), key,
        new CustomerApplicationService.CustomerCommand(request.email(), request.fullName(), request.phone()));
    var customer = application.view(created.user());
    return new CreatedCustomerView(customer.id(), customer.email(), customer.fullName(), customer.phone(),
        customer.active(), customer.appointmentCount(), created.invitationStatus().name());
  }

  record CreateCustomerRequest(@Email @NotBlank String email, @NotBlank @Size(max = 100) String fullName,
                               @Size(max = 30) String phone) {}
  record CreatedCustomerView(String id, String email, String fullName, String phone, boolean active,
                             long appointmentCount, String invitationStatus) {}
}
