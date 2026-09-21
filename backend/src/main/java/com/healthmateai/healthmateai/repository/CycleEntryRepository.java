package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.CycleEntry;
import com.healthmateai.healthmateai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CycleEntryRepository extends JpaRepository<CycleEntry, Long> {
    Optional<CycleEntry> findByUser(User user);
    Optional<CycleEntry> findByUserEmail(String email);
}
