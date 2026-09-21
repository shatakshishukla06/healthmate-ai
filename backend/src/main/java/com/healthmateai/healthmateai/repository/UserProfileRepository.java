package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUser(User user);
    Optional<UserProfile> findByUserEmail(String email); // Spring builds this query from the method name!
}
