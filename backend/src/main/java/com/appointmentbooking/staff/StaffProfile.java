package com.appointmentbooking.staff;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document("staff")
public record StaffProfile(@Id String id,@Indexed(unique=true,partialFilter="{'userId': {'$type': 'string'}}") String userId,String displayName,Set<String> serviceIds,String zoneId,Map<DayOfWeek,List<WorkingPeriod>> weeklySchedule,boolean active,java.time.Instant createdAt,java.time.Instant updatedAt,@Version Long version){public record WorkingPeriod(LocalTime start,LocalTime end){}}
