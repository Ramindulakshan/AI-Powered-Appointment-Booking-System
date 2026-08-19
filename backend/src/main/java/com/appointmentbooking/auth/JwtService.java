package com.appointmentbooking.auth;

import com.appointmentbooking.user.UserAccount;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final AuthProperties properties; private final SecretKey key;
  JwtService(AuthProperties properties) { this.properties=properties; this.key=Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8)); }
  String issue(UserAccount user) { var now=Instant.now(); return Jwts.builder().subject(user.id()).claim("email",user.email()).claim("roles",user.roles().stream().map(Enum::name).toList()).issuedAt(Date.from(now)).expiration(Date.from(now.plus(properties.accessTtl()))).signWith(key).compact(); }
  String subject(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject(); }
  AuthProperties properties() { return properties; }
}
