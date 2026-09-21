package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.DietPlan;
import com.healthmateai.healthmateai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {
    Optional<DietPlan> findByUserAndPlanDate(User user, LocalDate planDate);
}
