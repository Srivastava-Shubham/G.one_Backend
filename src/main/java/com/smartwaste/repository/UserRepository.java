package com.smartwaste.repository;

import com.smartwaste.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    // existing
    Optional<User> findByUsername(String username);

    // NEW: admin — get all users ordered by points descending (leaderboard)
    List<User> findAllByOrderByPointsDesc();
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
