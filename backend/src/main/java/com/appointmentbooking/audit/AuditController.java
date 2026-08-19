package com.appointmentbooking.audit;
import org.springframework.data.domain.*;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/admin/audit") public class AuditController{private final AuditRepository repo;AuditController(AuditRepository r){repo=r;}@GetMapping Page<AuditEvent> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return repo.findAll(PageRequest.of(page,Math.min(Math.max(size,1),100),Sort.by(Sort.Direction.DESC,"occurredAt")));}}
