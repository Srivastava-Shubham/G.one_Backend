package com.smartwaste.repository;

import com.smartwaste.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// JpaRepository gives you: save(), findById(), findAll(), delete(), count()... for FREE
// You just define any extra queries you need as method names
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
