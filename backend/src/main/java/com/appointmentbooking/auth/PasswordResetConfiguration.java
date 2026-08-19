package com.appointmentbooking.auth;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
class PasswordResetConfiguration {
  @Bean @ConditionalOnBean(JavaMailSender.class) @ConditionalOnExpression("'${app.password-reset.base-url:}'.length() > 0")
  PasswordResetDelivery smtpPasswordResetDelivery(JavaMailSender sender,@Value("${app.password-reset.base-url}") String baseUrl,@Value("${app.password-reset.from:no-reply@example.com}") String from){return (email,token)->{var message=new SimpleMailMessage();message.setFrom(from);message.setTo(email);message.setSubject("Reset your Serene password");message.setText("Use this link within 30 minutes to reset your password: "+baseUrl+"?token="+URLEncoder.encode(token,StandardCharsets.UTF_8));sender.send(message);};}
  @Bean @ConditionalOnMissingBean(PasswordResetDelivery.class) PasswordResetDelivery noOpPasswordResetDelivery(){return new NoOpPasswordResetDelivery();}

  @Bean @ConditionalOnBean(JavaMailSender.class) @ConditionalOnExpression("'${app.account-invitation.base-url:}'.length() > 0")
  AccountInvitationDelivery smtpAccountInvitationDelivery(JavaMailSender sender,@Value("${app.account-invitation.base-url}") String baseUrl,@Value("${app.password-reset.from:no-reply@example.com}") String from){return (email,token)->{var message=new SimpleMailMessage();message.setFrom(from);message.setTo(email);message.setSubject("Activate your Serene account");message.setText("Use this link within 24 hours to activate your account: "+baseUrl+"?token="+URLEncoder.encode(token,StandardCharsets.UTF_8));sender.send(message);return AccountInvitationDelivery.DeliveryStatus.SENT;};}

  @Bean @ConditionalOnMissingBean(AccountInvitationDelivery.class) AccountInvitationDelivery noOpAccountInvitationDelivery(){return new NoOpAccountInvitationDelivery();}
}
