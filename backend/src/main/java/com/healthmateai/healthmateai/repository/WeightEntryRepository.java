package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.entity.WeightEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, Long> {
    List<WeightEntry> findByUserOrderByRecordedDateAsc(User user);
    Optional<WeightEntry> findByUserAndRecordedDate(User user, LocalDate recordedDate);
    Optional<WeightEntry> findTopByUserOrderByRecordedDateDesc(User user);
    Optional<WeightEntry> findTopByUserOrderByRecordedDateAsc(User user);
}
