package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.FoodLog;
import com.healthmateai.healthmateai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FoodLogRepository extends JpaRepository<FoodLog, Long> {
    List<FoodLog> findByUserAndLoggedDate(User user, LocalDate date);

    // NEW for Phase 6: fetch a range of days at once, for the calorie trend chart
    List<FoodLog> findByUserAndLoggedDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
