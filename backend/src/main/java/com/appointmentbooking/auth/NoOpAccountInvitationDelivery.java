package com.appointmentbooking.auth;

class NoOpAccountInvitationDelivery implements AccountInvitationDelivery {
  @Override public DeliveryStatus send(String email, String rawToken) {
    return DeliveryStatus.NOT_CONFIGURED;
  }
}
