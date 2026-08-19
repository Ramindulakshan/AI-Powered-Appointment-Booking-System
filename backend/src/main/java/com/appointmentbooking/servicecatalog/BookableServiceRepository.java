package com.appointmentbooking.servicecatalog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface BookableServiceRepository extends MongoRepository<BookableService,String>{
  List<BookableService> findByActiveTrueOrderByNameAsc();
  Page<BookableService> findAllByOrderByNameAsc(Pageable pageable);
  Optional<BookableService> findByNormalizedName(String normalizedName);
  Optional<BookableService> findByNameIgnoreCase(String name);
}
