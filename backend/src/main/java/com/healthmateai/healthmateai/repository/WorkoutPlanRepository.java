package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.entity.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    Optional<WorkoutPlan> findByUserAndPlanDate(User user, LocalDate planDate);

    // NEW for Phase 6: fetch a range of days at once, for the workout/calorie-burn trend chart
    List<WorkoutPlan> findByUserAndPlanDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
