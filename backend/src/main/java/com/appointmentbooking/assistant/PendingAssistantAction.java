package com.appointmentbooking.assistant;
import java.time.Instant;import org.springframework.data.annotation.Id;import org.springframework.data.annotation.Version;import org.springframework.data.mongodb.core.index.Indexed;import org.springframework.data.mongodb.core.mapping.Document;
@Document("assistant_actions") public record PendingAssistantAction(@Id String id,String userId,String type,String serviceId,String staffId,Instant startTime,String notes,@Indexed(expireAfter="0s") Instant expiresAt,boolean consumed,@Version Long version){}
