package com.appointmentbooking.user;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface UserRepository extends MongoRepository<UserAccount,String> {
  Optional<UserAccount> findByEmailIgnoreCase(String email);
  Page<UserAccount> findByRolesContaining(UserAccount.Role role, Pageable pageable);
}
