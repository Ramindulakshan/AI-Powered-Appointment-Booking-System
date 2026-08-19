package com.appointmentbooking.appointment;
import java.time.Instant;import org.springframework.data.annotation.Id;import org.springframework.data.mongodb.core.index.CompoundIndex;import org.springframework.data.mongodb.core.index.Indexed;import org.springframework.data.mongodb.core.mapping.Document;
@Document("reservation_buckets") @CompoundIndex(name="staff_bucket_unique",def="{'staffId':1,'bucket':1}",unique=true)
public record ReservationBucket(@Id String id,String staffId,Instant bucket,String appointmentId,@Indexed(expireAfter="0s") Instant expiresAt){}
