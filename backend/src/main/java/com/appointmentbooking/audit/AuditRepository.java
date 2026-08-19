package com.appointmentbooking.audit;
import org.springframework.data.mongodb.repository.MongoRepository;public interface AuditRepository extends MongoRepository<AuditEvent,String>{}
