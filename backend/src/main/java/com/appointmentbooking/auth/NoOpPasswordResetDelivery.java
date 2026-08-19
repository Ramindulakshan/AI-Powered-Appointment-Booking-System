package com.appointmentbooking.auth;
class NoOpPasswordResetDelivery implements PasswordResetDelivery{public void send(String email,String rawToken){/* Deliberately does not log sensitive reset tokens. */}}
