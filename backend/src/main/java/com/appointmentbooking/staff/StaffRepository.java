package com.appointmentbooking.staff;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface StaffRepository extends MongoRepository<StaffProfile,String>{
  List<StaffProfile> findByActiveTrue();
  List<StaffProfile> findByServiceIdsContainingAndActiveTrue(String serviceId);
  Page<StaffProfile> findAllByOrderByDisplayNameAsc(Pageable pageable);
  Optional<StaffProfile> findByUserId(String userId);
}
