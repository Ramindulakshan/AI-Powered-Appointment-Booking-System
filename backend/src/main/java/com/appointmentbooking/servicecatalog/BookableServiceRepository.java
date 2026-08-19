package com.appointmentbooking.servicecatalog;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface BookableServiceRepository extends MongoRepository<BookableService,String>{List<BookableService> findByActiveTrueOrderByNameAsc();}
