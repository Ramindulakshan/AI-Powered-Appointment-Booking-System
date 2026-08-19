package com.appointmentbooking.configuration;

import com.appointmentbooking.user.UserAccount;
import com.appointmentbooking.user.UserRepository;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdmin implements ApplicationRunner {
  private static final Pattern EMAIL=Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
  private final UserRepository users; private final PasswordEncoder encoder; private final String email,password;
  BootstrapAdmin(UserRepository users,PasswordEncoder encoder,@Value("${app.bootstrap-admin.email:}") String email,@Value("${app.bootstrap-admin.password:}") String password){this.users=users;this.encoder=encoder;this.email=email;this.password=password;}
  public void run(ApplicationArguments args){
    if(email.isBlank()&&password.isBlank())return;
    if(email.isBlank()||password.isBlank())throw new IllegalStateException("BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD must be provided together");
    if(!EMAIL.matcher(email).matches())throw new IllegalStateException("BOOTSTRAP_ADMIN_EMAIL must be a valid email address");
    if(password.length()<10)throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 10 characters");
    users.findByEmailIgnoreCase(email).orElseGet(()->{var now=Instant.now();return users.save(new UserAccount(null,email.toLowerCase(Locale.ROOT),encoder.encode(password),"System Administrator",null,Set.of(UserAccount.Role.ADMIN),true,now,now,null));});
  }
}
