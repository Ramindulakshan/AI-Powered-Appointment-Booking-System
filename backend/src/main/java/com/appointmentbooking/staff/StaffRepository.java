package com.appointmentbooking.staff;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface StaffRepository extends MongoRepository<StaffProfile,String>{List<StaffProfile> findByActiveTrue();List<StaffProfile> findByServiceIdsContainingAndActiveTrue(String serviceId);}
