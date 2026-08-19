package com.appointmentbooking.auth;
/** Integration boundary. Production deployments must provide a mail-backed implementation. */
public interface PasswordResetDelivery{void send(String email,String rawToken);}
