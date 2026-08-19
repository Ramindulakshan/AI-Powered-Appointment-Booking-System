package com.appointmentbooking.shared;

import com.appointmentbooking.audit.PrivilegedAuditService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiExceptionHandler {
  private final PrivilegedAuditService audit;
  ApiExceptionHandler(PrivilegedAuditService audit) { this.audit = audit; }

  @ExceptionHandler(ApiException.class) ResponseEntity<ApiError> known(ApiException ex, HttpServletRequest request) { auditRejected(request); return response(ex.status(), ex.code(), ex.getMessage(), Map.of()); }
  @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex, HttpServletRequest request) {
    var fields=new LinkedHashMap<String,String>(); ex.getBindingResult().getFieldErrors().forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
    auditRejected(request);
    return response(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Request validation failed",fields);
  }
  @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ApiError> denied() { return response(HttpStatus.FORBIDDEN,"FORBIDDEN","You do not have permission to perform this action",Map.of()); }
  @ExceptionHandler({IllegalArgumentException.class, MissingRequestHeaderException.class, MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class}) ResponseEntity<ApiError> badRequest(Exception ex, HttpServletRequest request) { auditRejected(request); return response(HttpStatus.BAD_REQUEST,"BAD_REQUEST","The request is invalid",Map.of()); }
  @ExceptionHandler(NoSuchElementException.class) ResponseEntity<ApiError> notFound() { return response(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND","The requested resource was not found",Map.of()); }
  @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class) ResponseEntity<ApiError> conflict() { return response(HttpStatus.CONFLICT,"RESOURCE_CONFLICT","The resource conflicts with existing data",Map.of()); }
  @ExceptionHandler(Exception.class) ResponseEntity<ApiError> unknown(Exception ex, HttpServletRequest request) {
    return response(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_ERROR","An unexpected error occurred",Map.of());
  }
  private ResponseEntity<ApiError> response(HttpStatus status,String code,String message,Map<String,String> fields) {
    String correlation=MDC.get("traceId"); if(correlation==null) correlation="unavailable";
    return ResponseEntity.status(status).body(new ApiError(code,message,correlation,Instant.now(),fields));
  }
  private void auditRejected(HttpServletRequest request) {
    if (!"POST".equals(request.getMethod())) return;
    String type=switch(request.getRequestURI()){
      case "/api/v1/admin/services" -> "SERVICE";
      case "/api/v1/admin/staff" -> "STAFF";
      case "/api/v1/admin/customers" -> "CUSTOMER";
      default -> null;
    };
    if(type==null)return;
    String actor=request.getUserPrincipal()==null?"unavailable":request.getUserPrincipal().getName();
    audit.record(actor,type+"_CREATE_REJECTED",type,"unassigned","FAILED");
  }
}
