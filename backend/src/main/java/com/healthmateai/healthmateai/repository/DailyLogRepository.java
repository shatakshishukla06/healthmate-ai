package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.DailyLog;
import com.healthmateai.healthmateai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {
    Optional<DailyLog> findByUserAndLogDate(User user, LocalDate logDate);
}
