package com.appointmentbooking.auth;

import com.appointmentbooking.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtService jwt; private final UserRepository users;
  JwtAuthenticationFilter(JwtService jwt, UserRepository users) { this.jwt=jwt; this.users=users; }
  @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
    String h=req.getHeader("Authorization");
    if(h!=null && h.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication()==null) try {
      users.findById(jwt.subject(h.substring(7))).filter(u -> u.active()).ifPresent(u -> {
        var authorities=u.roles().stream().map(r -> new SimpleGrantedAuthority("ROLE_"+r.name())).toList();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.id(),null,authorities));
      });
    } catch(RuntimeException ignored) { /* Invalid credentials remain unauthenticated. */ }
    chain.doFilter(req,res);
  }
}
