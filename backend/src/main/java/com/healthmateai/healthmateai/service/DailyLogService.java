package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.DailyLogResponse;
import com.healthmateai.healthmateai.entity.DailyLog;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.repository.DailyLogRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DailyLogService {

    private final DailyLogRepository dailyLogRepository;
    private final UserRepository userRepository;

    // Fixed, sensible defaults - matches what the dashboard UI already displayed
    // ("/2.5L" and "/10,000"). Not stored per-user yet; a reasonable future
    // enhancement would be making these part of the user's profile.
    private static final int WATER_TARGET_ML = 2500;
    private static final int STEPS_TARGET = 10000;

    public DailyLogResponse getToday(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DailyLog log = dailyLogRepository.findByUserAndLogDate(user, LocalDate.now())
                .orElse(null);

        int water = log != null ? log.getWaterMl() : 0;
        int steps = log != null ? log.getSteps() : 0;

        return new DailyLogResponse(LocalDate.now(), water, WATER_TARGET_ML, steps, STEPS_TARGET);
    }

    // Adds to today's water total - matches the natural "log a glass" UX
    // (each tap adds an amount, rather than replacing the whole day's total).
    public DailyLogResponse addWater(String userEmail, int amountMl) {
        DailyLog log = getOrCreateToday(userEmail);
        log.setWaterMl(log.getWaterMl() + amountMl);
        dailyLogRepository.save(log);
        return getToday(userEmail);
    }

    // Sets (not adds) today's step count - steps are usually a running total from
    // a single source (a phone/tracker or manual end-of-day entry), not incremental taps.
    public DailyLogResponse setSteps(String userEmail, int steps) {
        DailyLog log = getOrCreateToday(userEmail);
        log.setSteps(steps);
        dailyLogRepository.save(log);
        return getToday(userEmail);
    }

    private DailyLog getOrCreateToday(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return dailyLogRepository.findByUserAndLogDate(user, LocalDate.now())
                .orElseGet(() -> {
                    DailyLog newLog = new DailyLog();
                    newLog.setUser(user);
                    newLog.setLogDate(LocalDate.now());
                    newLog.setWaterMl(0);
                    newLog.setSteps(0);
                    return newLog;
                });
    }
}
