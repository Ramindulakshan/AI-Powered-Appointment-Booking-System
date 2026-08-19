package com.appointmentbooking.auth;

import com.appointmentbooking.shared.ApiException;
import com.appointmentbooking.user.UserAccount;
import com.appointmentbooking.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository users; private final RefreshTokenRepository tokens; private final PasswordResetTokenRepository resets; private final PasswordResetDelivery resetDelivery; private final PasswordEncoder passwords; private final JwtService jwt; private final SecureRandom random=new SecureRandom();
  AuthService(UserRepository users,RefreshTokenRepository tokens,PasswordResetTokenRepository resets,PasswordResetDelivery resetDelivery,PasswordEncoder passwords,JwtService jwt){this.users=users;this.tokens=tokens;this.resets=resets;this.resetDelivery=resetDelivery;this.passwords=passwords;this.jwt=jwt;}
  AuthResponse register(String email,String password,String name,String phone){
    try { var now=Instant.now();var user=users.save(new UserAccount(null,email.trim().toLowerCase(Locale.ROOT),passwords.encode(password),name.trim(),phone,Set.of(UserAccount.Role.CUSTOMER),true,now,now,null)); return createSession(user); }
    catch(DuplicateKeyException ex){throw new ApiException(HttpStatus.CONFLICT,"EMAIL_EXISTS","An account with this email already exists");}
  }
  AuthResponse login(String email,String password){ var user=users.findByEmailIgnoreCase(email).filter(UserAccount::active).filter(u->passwords.matches(password,u.passwordHash())).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_CREDENTIALS","Email or password is incorrect")); return createSession(user); }
  synchronized AuthResponse refresh(String raw){ var found=tokens.findByTokenHash(hash(raw));if(found.isPresent()&&found.get().revokedAt()!=null){revokeUserTokens(found.get().userId());tokens.delete(found.get());throw new ApiException(HttpStatus.UNAUTHORIZED,"REFRESH_REPLAY_DETECTED","Refresh token reuse was detected; all sessions were revoked");}var stored=found.filter(t->t.expiresAt().isAfter(Instant.now())).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_REFRESH_TOKEN","Refresh token is invalid or expired")); tokens.save(new RefreshToken(stored.id(),stored.tokenHash(),stored.userId(),stored.expiresAt(),Instant.now())); var user=users.findById(stored.userId()).filter(UserAccount::active).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_REFRESH_TOKEN","Account is unavailable")); return createSession(user); }
  void logout(String raw){ tokens.findByTokenHash(hash(raw)).filter(t->t.revokedAt()==null).ifPresent(t->tokens.save(new RefreshToken(t.id(),t.tokenHash(),t.userId(),t.expiresAt(),Instant.now()))); }
  UserAccount me(String id){return users.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User was not found"));}
  long refreshTtlSeconds(){return jwt.properties().refreshTtl().toSeconds();}
  synchronized void forgotPassword(String email){users.findByEmailIgnoreCase(email).filter(UserAccount::active).ifPresent(user->{invalidateResetTokens(user.id());String raw=randomToken();resets.save(new PasswordResetToken(null,hash(raw),user.id(),Instant.now().plus(Duration.ofMinutes(30)),null));resetDelivery.send(user.email(),raw);});}
  synchronized void resetPassword(String raw,String password){var token=resets.findByTokenHash(hash(raw)).filter(t->t.usedAt()==null&&t.expiresAt().isAfter(Instant.now())).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"INVALID_RESET_TOKEN","Reset token is invalid or expired"));var u=users.findById(token.userId()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"INVALID_RESET_TOKEN","Reset token is invalid or expired"));users.save(new UserAccount(u.id(),u.email(),passwords.encode(password),u.fullName(),u.phone(),u.roles(),u.active(),u.createdAt(),Instant.now(),u.version()));invalidateResetTokens(u.id());revokeUserTokens(u.id());}
  private AuthResponse createSession(UserAccount user){ byte[] bytes=new byte[48];random.nextBytes(bytes);String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); tokens.save(new RefreshToken(null,hash(refresh),user.id(),Instant.now().plus(jwt.properties().refreshTtl()),null)); return new AuthResponse(jwt.issue(user),refresh,jwt.properties().accessTtl().toSeconds(),new UserView(user.id(),user.email(),user.fullName(),user.roles())); }
  private String randomToken(){byte[] bytes=new byte[48];random.nextBytes(bytes);return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}
  private void revokeUserTokens(String userId){tokens.findByUserId(userId).stream().filter(t->t.revokedAt()==null).forEach(t->tokens.save(new RefreshToken(t.id(),t.tokenHash(),t.userId(),t.expiresAt(),Instant.now())));}
  private void invalidateResetTokens(String userId){var now=Instant.now();resets.findByUserId(userId).stream().filter(t->t.usedAt()==null).forEach(t->resets.save(new PasswordResetToken(t.id(),t.tokenHash(),t.userId(),t.expiresAt(),now)));}
  private String hash(String value){try{return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
  public record AuthResponse(String accessToken,String refreshToken,long expiresIn,UserView user){}
  public record UserView(String id,String email,String fullName,Set<UserAccount.Role> roles){}
}
