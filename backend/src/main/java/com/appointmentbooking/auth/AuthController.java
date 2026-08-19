package com.appointmentbooking.auth;

import com.appointmentbooking.shared.ApiException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
  private static final String COOKIE="appointment_refresh";
  private final AuthService service;private final AccountProvisioningService provisioning;private final boolean secureCookie;
  AuthController(AuthService service,AccountProvisioningService provisioning,@Value("${app.auth-cookie-secure:false}") boolean secureCookie){this.service=service;this.provisioning=provisioning;this.secureCookie=secureCookie;}
  @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) AuthService.AuthResponse register(@Valid @RequestBody RegisterRequest r,HttpServletResponse response){var session=service.register(r.email(),r.password(),r.fullName(),r.phone());setCookie(response,session.refreshToken(),service.refreshTtlSeconds());return session;}
  @PostMapping("/login") Object login(@Valid @RequestBody LoginRequest r,@RequestHeader(name="X-Client-Type",required=false) String clientType,HttpServletResponse response){var session=service.login(r.email(),r.password());setCookie(response,session.refreshToken(),service.refreshTtlSeconds());return "browser".equals(clientType)?BrowserAuthResponse.from(session):session;}
  @PostMapping("/refresh") Object refresh(@RequestBody(required=false) @Valid TokenRequest request,@CookieValue(name=COOKIE,required=false) String cookie,HttpServletResponse response){var session=service.refresh(resolve(request,cookie));setCookie(response,session.refreshToken(),service.refreshTtlSeconds());return request==null?BrowserAuthResponse.from(session):session;}
  @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) void logout(@RequestBody(required=false) @Valid TokenRequest request,@CookieValue(name=COOKIE,required=false) String cookie,HttpServletResponse response){service.logout(resolve(request,cookie));setCookie(response,"",0);}
  @GetMapping("/me") AuthService.UserView me(Authentication a){var u=service.me(a.getName());return new AuthService.UserView(u.id(),u.email(),u.fullName(),u.roles());}
  @PostMapping("/forgot-password") @ResponseStatus(HttpStatus.ACCEPTED) void forgot(@Valid @RequestBody ForgotRequest r){service.forgotPassword(r.email());}
  @PostMapping("/reset-password") @ResponseStatus(HttpStatus.NO_CONTENT) void reset(@Valid @RequestBody ResetRequest r){service.resetPassword(r.token(),r.newPassword());}
  @PostMapping("/activate") @ResponseStatus(HttpStatus.NO_CONTENT) void activate(@Valid @RequestBody ActivateRequest r){provisioning.activate(r.token(),r.password());}
  private String resolve(TokenRequest request,String cookie){String value=request!=null?request.refreshToken():cookie;if(value==null||value.isBlank())throw new ApiException(HttpStatus.BAD_REQUEST,"REFRESH_TOKEN_REQUIRED","Refresh token is required");return value;}
  private void setCookie(HttpServletResponse response,String value,long maxAge){response.addHeader(HttpHeaders.SET_COOKIE,ResponseCookie.from(COOKIE,value).httpOnly(true).secure(secureCookie).sameSite("Strict").path("/api/v1/auth").maxAge(maxAge).build().toString());}
  record RegisterRequest(@Email @NotBlank String email,@Size(min=10,max=128) String password,@NotBlank @Size(max=100) String fullName,@Size(max=30) String phone){}
  record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
  record TokenRequest(@NotBlank String refreshToken){}
  record ForgotRequest(@Email @NotBlank String email){}
  record ResetRequest(@NotBlank String token,@Size(min=10,max=128) String newPassword){}
  record ActivateRequest(@NotBlank String token,@Size(min=10,max=128) String password){}
  record BrowserAuthResponse(String accessToken,long expiresIn,AuthService.UserView user){static BrowserAuthResponse from(AuthService.AuthResponse response){return new BrowserAuthResponse(response.accessToken(),response.expiresIn(),response.user());}}
}
