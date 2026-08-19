package com.appointmentbooking.auth;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration @EnableMethodSecurity
public class SecurityConfiguration {
  @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
  @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception { return c.getAuthenticationManager(); }
  @Bean SecurityFilterChain chain(HttpSecurity http,JwtAuthenticationFilter jwt,AuthenticationRateLimitFilter rateLimit,CorsConfigurationSource cors) throws Exception {
    return http.csrf(c->c.disable()).cors(c->c.configurationSource(cors)).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->writeSecurityError(res,401,"UNAUTHORIZED","Authentication is required")).accessDeniedHandler((req,res,ex)->writeSecurityError(res,403,"FORBIDDEN","You do not have permission to perform this action")))
      .authorizeHttpRequests(a->a.requestMatchers("/api/v1/auth/register","/api/v1/auth/login","/api/v1/auth/refresh","/api/v1/auth/logout","/api/v1/auth/forgot-password","/api/v1/auth/reset-password","/api/v1/auth/activate","/actuator/health/**").permitAll().requestMatchers(HttpMethod.GET,"/api/v1/services/**","/api/v1/staff/**","/api/v1/availability/**").permitAll().requestMatchers(HttpMethod.POST,"/api/v1/admin/services/**","/api/v1/admin/staff/**","/api/v1/admin/customers/**").hasRole("ADMIN").requestMatchers(HttpMethod.PUT,"/api/v1/admin/services/**","/api/v1/admin/staff/**","/api/v1/admin/customers/**").hasRole("ADMIN").requestMatchers(HttpMethod.DELETE,"/api/v1/admin/services/**","/api/v1/admin/staff/**","/api/v1/admin/customers/**").hasRole("ADMIN").requestMatchers("/api/v1/admin/audit/**").hasRole("ADMIN").requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN","STAFF").anyRequest().authenticated())
      .addFilterBefore(rateLimit,UsernamePasswordAuthenticationFilter.class)
      .addFilterAfter(jwt,AuthenticationRateLimitFilter.class)
      .build();
  }
  private static void writeSecurityError(jakarta.servlet.http.HttpServletResponse res,int status,String code,String message) throws java.io.IOException {res.setStatus(status);res.setContentType(MediaType.APPLICATION_JSON_VALUE);res.getWriter().write("{\"code\":\""+code+"\",\"message\":\""+message+"\",\"correlationId\":\"unavailable\",\"timestamp\":\""+java.time.Instant.now()+"\",\"fieldErrors\":{}}");}
  @Bean CorsConfigurationSource cors(@Value("${app.cors-origins}") List<String> origins){ var c=new CorsConfiguration(); c.setAllowedOrigins(origins); c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS")); c.setAllowedHeaders(List.of("Authorization","Content-Type","Idempotency-Key","X-Client-Type")); c.setAllowCredentials(true); var s=new UrlBasedCorsConfigurationSource(); s.registerCorsConfiguration("/**",c); return s; }
}
