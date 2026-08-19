package com.appointmentbooking.appointment;
import java.util.List;import org.springframework.data.mongodb.repository.MongoRepository;
public interface ReservationBucketRepository extends MongoRepository<ReservationBucket,String>{long deleteByAppointmentId(String appointmentId);List<ReservationBucket> findByAppointmentId(String appointmentId);}
