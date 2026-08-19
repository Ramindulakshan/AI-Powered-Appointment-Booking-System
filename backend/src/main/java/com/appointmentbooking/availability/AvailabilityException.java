package com.appointmentbooking.availability;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
@Document("availability_exceptions") @CompoundIndex(name="staff_exception_time",def="{'staffId':1,'startTime':1,'endTime':1}")
public record AvailabilityException(@Id String id,String staffId,Instant startTime,Instant endTime,String reason){}
