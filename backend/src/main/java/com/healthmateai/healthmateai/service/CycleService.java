package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.CycleRequest;
import com.healthmateai.healthmateai.dto.CycleResponse;
import com.healthmateai.healthmateai.entity.CycleEntry;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.repository.CycleEntryRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class CycleService {

    private final CycleEntryRepository cycleEntryRepository;
    private final UserRepository userRepository;

    // Same upsert pattern as ProfileService: update if it exists, create if it doesn't.
    public CycleResponse saveOrUpdate(String userEmail, CycleRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CycleEntry entry = cycleEntryRepository.findByUser(user).orElse(new CycleEntry());
        entry.setUser(user);
        entry.setPeriodStartDate(request.getPeriodStartDate());
        entry.setAverageCycleLength(request.getAverageCycleLength());
        entry.setSymptoms(request.getSymptoms());
        entry.setNotes(request.getNotes());

        cycleEntryRepository.save(entry);

        return buildResponse(entry);
    }

    public CycleResponse getCycle(String userEmail) {
        CycleEntry entry = cycleEntryRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException(
                        "No cycle information saved yet. Add your last period date to get started."));

        return buildResponse(entry);
    }

    // All calculation logic lives here, clearly separated from persistence -
    // same philosophy as CalorieCalculationService: pure math, easy to explain in a viva.
    private CycleResponse buildResponse(CycleEntry entry) {
        LocalDate start = entry.getPeriodStartDate();
        int cycleLength = entry.getAverageCycleLength();
        LocalDate today = LocalDate.now();

        long daysSinceStart = ChronoUnit.DAYS.between(start, today);
        long dayInCycle = ((daysSinceStart % cycleLength) + cycleLength) % cycleLength; // handles future-dated start too

        String phase;
        String tip;
        if (dayInCycle < 5) {
            phase = "Menstrual phase (estimated)";
            tip = "Focus on hydration, gentle movement like walking or stretching, and extra rest if you need it.";
        } else if (dayInCycle < 13) {
            phase = "Follicular phase (estimated)";
            tip = "Energy levels often rise during this window - a good general time for regular activity and balanced meals.";
        } else if (dayInCycle < 16) {
            phase = "Ovulation window (estimated)";
            tip = "Stay hydrated and keep meals balanced with protein and fiber, as usual.";
        } else {
            phase = "Luteal phase (estimated)";
            tip = "Some people notice more fatigue or cravings here - gentle activity, regular meals, and good sleep can help.";
        }

        LocalDate estimatedNext = start.plusDays(cycleLength);
        while (!estimatedNext.isAfter(today)) {
            estimatedNext = estimatedNext.plusDays(cycleLength);
        }
        int daysUntilNext = (int) ChronoUnit.DAYS.between(today, estimatedNext);

        return new CycleResponse(
                start, cycleLength, entry.getSymptoms(), entry.getNotes(),
                phase, estimatedNext, daysUntilNext, tip
        );
    }
}
