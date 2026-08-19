package com.appointmentbooking.availability;
import java.time.Instant;import java.util.List;import org.springframework.data.mongodb.repository.MongoRepository;import org.springframework.data.mongodb.repository.Query;
public interface AvailabilityExceptionRepository extends MongoRepository<AvailabilityException,String>{@Query("{'staffId':?0,'startTime':{$lt:?2},'endTime':{$gt:?1}}") List<AvailabilityException> overlapping(String staffId,Instant start,Instant end);}
