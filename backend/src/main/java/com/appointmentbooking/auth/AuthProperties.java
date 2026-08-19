package com.appointmentbooking.auth;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import jakarta.validation.constraints.AssertTrue;import jakarta.validation.constraints.NotBlank;import jakarta.validation.constraints.NotNull;import jakarta.validation.constraints.Size;import org.springframework.validation.annotation.Validated;
@ConfigurationProperties("app.jwt") @Validated
public record AuthProperties(@NotBlank @Size(min=32) String secret,@NotNull Duration accessTtl,@NotNull Duration refreshTtl) {
  @AssertTrue(message="JWT access and refresh TTL values must be positive")
  public boolean hasPositiveTtls(){return accessTtl!=null&&refreshTtl!=null&&!accessTtl.isNegative()&&!accessTtl.isZero()&&!refreshTtl.isNegative()&&!refreshTtl.isZero();}
}
