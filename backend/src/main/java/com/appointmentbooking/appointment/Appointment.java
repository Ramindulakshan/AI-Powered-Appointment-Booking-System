package com.appointmentbooking.appointment;
import java.time.Instant;
import org.springframework.data.annotation.Id;import org.springframework.data.annotation.Version;import org.springframework.data.mongodb.core.index.CompoundIndex;import org.springframework.data.mongodb.core.mapping.Document;
@Document("appointments") @CompoundIndex(name="staff_start",def="{'staffId':1,'startTime':1}") @CompoundIndex(name="customer_start",def="{'customerId':1,'startTime':-1}") @CompoundIndex(name="customer_idempotency_unique",def="{'customerId':1,'idempotencyKey':1}",unique=true)
public record Appointment(@Id String id,String customerId,String staffId,String serviceId,Instant startTime,Instant endTime,Status status,String customerNotes,String idempotencyKey,String payloadFingerprint,Instant createdAt,Instant updatedAt,@Version Long version){public enum Status{PENDING,CONFIRMED,CANCELLED,COMPLETED,NO_SHOW}}
