package com.appointmentbooking.auth;

public interface AccountInvitationDelivery {
  DeliveryStatus send(String email, String rawToken);

  enum DeliveryStatus { SENT, NOT_CONFIGURED, FAILED }
}
