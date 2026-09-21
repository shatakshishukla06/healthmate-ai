package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.*;
import com.healthmateai.healthmateai.entity.FoodLog;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.entity.WeightEntry;
import com.healthmateai.healthmateai.entity.WorkoutPlan;
import com.healthmateai.healthmateai.repository.FoodLogRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import com.healthmateai.healthmateai.repository.WeightEntryRepository;
import com.healthmateai.healthmateai.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final WeightEntryRepository weightEntryRepository;
    private final FoodLogRepository foodLogRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    // ---- 1. Add or update a weigh-in ----
    // If they already logged a weight for that date, we UPDATE it instead of creating
    // a second row - stops duplicate entries if someone taps "save" twice by accident.
    public WeightEntryResponse addWeightEntry(String userEmail, WeightEntryRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate date = request.getRecordedDate() != null ? request.getRecordedDate() : LocalDate.now();

        WeightEntry entry = weightEntryRepository.findByUserAndRecordedDate(user, date)
                .orElse(new WeightEntry());

        entry.setUser(user);
        entry.setRecordedDate(date);
        entry.setWeightKg(request.getWeightKg());

        weightEntryRepository.save(entry);

        return new WeightEntryResponse(entry.getId(), entry.getWeightKg(), entry.getRecordedDate());
    }

    // ---- 2. Full weight history, oldest to newest ----
    public List<WeightEntryResponse> getWeightHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return weightEntryRepository.findByUserOrderByRecordedDateAsc(user).stream()
                .map(e -> new WeightEntryResponse(e.getId(), e.getWeightKg(), e.getRecordedDate()))
                .toList();
    }

    // ---- 3. Progress summary ----
    public ProgressSummaryResponse getProgressSummary(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Try to get their profile for target weight - if missing, we just show weight
        // progress without a target (target fields become null, not an error).
        Double targetWeight = null;
        Double profileWeight = null;
        try {
            ProfileResponse profile = profileService.getProfile(userEmail);
            targetWeight = profile.getTargetWeightKg();
            profileWeight = profile.getWeightKg();
        } catch (RuntimeException ignored) {
            // no profile yet - that's fine, we just won't have a target or fallback weight
        }

        Optional<WeightEntry> latestEntry = weightEntryRepository.findTopByUserOrderByRecordedDateDesc(user);
        Optional<WeightEntry> firstEntry = weightEntryRepository.findTopByUserOrderByRecordedDateAsc(user);

        // If they haven't logged any weigh-ins yet, fall back to the weight they entered
        // in their Phase 2 profile, so this endpoint never returns empty/broken data.
        double currentWeight = latestEntry
                .map(WeightEntry::getWeightKg)
                .orElse(profileWeight != null ? profileWeight : 0.0);

        double startingWeight = profileWeight != null
                ? profileWeight
                : firstEntry.map(WeightEntry::getWeightKg).orElse(currentWeight);

        double weightChange = round(currentWeight - startingWeight);

        Double progressPercentage = null;
        if (targetWeight != null) {
            double totalChangeNeeded = targetWeight - startingWeight;
            if (totalChangeNeeded != 0) {
                double actualChange = currentWeight - startingWeight;
                double raw = (actualChange / totalChangeNeeded) * 100.0;
                progressPercentage = round(Math.max(0, Math.min(raw, 100)));
            }
        }

        int totalEntries = weightEntryRepository.findByUserOrderByRecordedDateAsc(user).size();

        // ---- last 7 days, reusing Phase 3 & Phase 5 data ----
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6); // 7-day window including today

        List<FoodLog> recentLogs = foodLogRepository.findByUserAndLoggedDateBetween(user, sevenDaysAgo, today);
        Double avgDailyCalories = null;
        if (!recentLogs.isEmpty()) {
            double totalCalories = recentLogs.stream()
                    .mapToDouble(log -> log.getFood().getCalories() * log.getQuantity())
                    .sum();
            long distinctDaysLogged = recentLogs.stream().map(FoodLog::getLoggedDate).distinct().count();
            avgDailyCalories = round(totalCalories / distinctDaysLogged);
        }

        List<WorkoutPlan> recentWorkouts = workoutPlanRepository.findByUserAndPlanDateBetween(user, sevenDaysAgo, today);
        int workoutsGenerated = recentWorkouts.size();
        double totalCaloriesBurned = round(recentWorkouts.stream()
                .mapToDouble(WorkoutPlan::getTotalCaloriesBurned)
                .sum());

        return new ProgressSummaryResponse(
                round(currentWeight), round(startingWeight), targetWeight, weightChange, progressPercentage,
                totalEntries, avgDailyCalories, workoutsGenerated, totalCaloriesBurned
        );
    }

    // ---- 4. Chart-ready data for the last 7 days (weight trend uses FULL history instead) ----
    public ProgressChartResponse getChartData(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Weight trend: full history the user has logged, oldest to newest.
        List<WeightPointResponse> weightTrend = weightEntryRepository.findByUserOrderByRecordedDateAsc(user).stream()
                .map(e -> new WeightPointResponse(e.getRecordedDate(), e.getWeightKg()))
                .collect(Collectors.toCollection(ArrayList::new));

        // If they have no weigh-ins logged yet, show their profile weight as a single
        // "today" point so the chart isn't completely empty on day one.
        if (weightTrend.isEmpty()) {
            try {
                ProfileResponse profile = profileService.getProfile(userEmail);
                weightTrend.add(new WeightPointResponse(LocalDate.now(), profile.getWeightKg()));
            } catch (RuntimeException ignored) {
                // no profile either - leave the chart empty, nothing to show yet
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6);

        // Calorie trend: group Phase 3's food logs by date, sum calories per day.
        List<FoodLog> recentLogs = foodLogRepository.findByUserAndLoggedDateBetween(user, sevenDaysAgo, today);
        Map<LocalDate, Double> caloriesByDate = new TreeMap<>();
        for (FoodLog log : recentLogs) {
            double calories = log.getFood().getCalories() * log.getQuantity();
            caloriesByDate.merge(log.getLoggedDate(), calories, Double::sum);
        }
        List<CaloriePointResponse> calorieTrend = caloriesByDate.entrySet().stream()
                .map(e -> new CaloriePointResponse(e.getKey(), round(e.getValue())))
                .toList();

        // Workout trend: Phase 5's workout plans already store daily totals - just list them.
        List<WorkoutPlan> recentWorkouts = workoutPlanRepository.findByUserAndPlanDateBetween(user, sevenDaysAgo, today);
        List<WorkoutPointResponse> workoutTrend = recentWorkouts.stream()
                .sorted(Comparator.comparing(WorkoutPlan::getPlanDate))
                .map(w -> new WorkoutPointResponse(w.getPlanDate(), w.getTotalCaloriesBurned(), w.getTotalDurationMinutes()))
                .toList();

        return new ProgressChartResponse(weightTrend, calorieTrend, workoutTrend);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
