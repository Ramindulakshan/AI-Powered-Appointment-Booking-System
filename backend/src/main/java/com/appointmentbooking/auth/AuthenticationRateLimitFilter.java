package com.appointmentbooking.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** A single-node safety limit. Deployments with multiple nodes should use a shared limiter. */
@Component
class AuthenticationRateLimitFilter extends OncePerRequestFilter {
  private static final Set<String> LIMITED=Set.of("/api/v1/auth/login","/api/v1/auth/register","/api/v1/auth/refresh","/api/v1/auth/forgot-password","/api/v1/auth/reset-password","/api/v1/auth/activate","/api/v1/assistant/natural");
  private final ConcurrentHashMap<String,Window> windows=new ConcurrentHashMap<>();
  @Override protected boolean shouldNotFilter(HttpServletRequest request){return !"POST".equals(request.getMethod())||!LIMITED.contains(request.getRequestURI());}
  @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
    long minute=Instant.now().getEpochSecond()/60;String key=request.getRemoteAddr()+"|"+request.getRequestURI();int limit=request.getRequestURI().endsWith("forgot-password")||request.getRequestURI().endsWith("register")?5:request.getRequestURI().endsWith("/natural")?20:10;
    Window current=windows.compute(key,(ignored,old)->old==null||old.minute()!=minute?new Window(minute,1):new Window(minute,old.count()+1));
    if(current.count()>limit){response.setStatus(429);response.setContentType(MediaType.APPLICATION_JSON_VALUE);response.getWriter().write("{\"code\":\"RATE_LIMITED\",\"message\":\"Too many requests. Please wait and try again.\",\"correlationId\":\"unavailable\",\"timestamp\":\""+Instant.now()+"\",\"fieldErrors\":{}}");return;}
    if(windows.size()>10000)windows.entrySet().removeIf(entry->entry.getValue().minute()<minute-1);
    chain.doFilter(request,response);
  }
  private record Window(long minute,int count){}
}
