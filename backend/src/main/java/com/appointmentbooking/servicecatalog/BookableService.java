package com.appointmentbooking.servicecatalog;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@Document("services")
public record BookableService(@Id String id,String name,String description,int durationMinutes,long priceMinor,String currency,boolean active,Instant createdAt,Instant updatedAt) {}
