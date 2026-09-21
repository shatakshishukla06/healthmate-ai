package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.dto.WorkoutPlanItemResponse;
import com.healthmateai.healthmateai.dto.WorkoutPlanResponse;
import com.healthmateai.healthmateai.entity.*;
import com.healthmateai.healthmateai.exception.WorkoutPlanGenerationException;
import com.healthmateai.healthmateai.exception.WorkoutPlanNotFoundException;
import com.healthmateai.healthmateai.repository.ExerciseRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import com.healthmateai.healthmateai.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class WorkoutPlanService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    // How many MAIN exercises to include per fitness level.
    // Each main exercise is fixed at 4 minutes - simple and predictable.
    private static final Map<FitnessLevel, Integer> MAIN_EXERCISE_COUNT = Map.of(
            FitnessLevel.BEGINNER, 3,
            FitnessLevel.INTERMEDIATE, 4,
            FitnessLevel.ADVANCED, 6
    );

    private static final double MAIN_EXERCISE_MINUTES = 4.0;
    private static final double WARMUP_MINUTES = 3.0;
    private static final double COOLDOWN_MINUTES = 3.0;

    public WorkoutPlanResponse generatePlan(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fitness level comes from Phase 2's profile. If they never set one, default to BEGINNER -
        // safer to under-challenge someone than to hand a beginner an advanced workout.
        FitnessLevel fitnessLevel;
        try {
            ProfileResponse profile = profileService.getProfile(userEmail);
            fitnessLevel = profile.getFitnessLevel() != null ? profile.getFitnessLevel() : FitnessLevel.BEGINNER;
        } catch (RuntimeException ex) {
            throw new WorkoutPlanGenerationException(
                    "Please complete your profile first - we use it to pick a safe fitness level for you.");
        }

        LocalDate today = LocalDate.now();
        workoutPlanRepository.findByUserAndPlanDate(user, today)
                .ifPresent(workoutPlanRepository::delete);

        List<Exercise> allExercises = exerciseRepository.findAll();

        List<Exercise> warmups = allExercises.stream()
                .filter(e -> e.getCategory() == ExerciseCategory.WARMUP)
                .toList();
        List<Exercise> cooldowns = allExercises.stream()
                .filter(e -> e.getCategory() == ExerciseCategory.COOLDOWN)
                .toList();

        // "Suitable" means: at or below the user's fitness level.
        // A BEGINNER only gets BEGINNER exercises. An ADVANCED user gets everything.
        List<Exercise> mainCandidates = allExercises.stream()
                .filter(e -> e.getCategory() == ExerciseCategory.MAIN)
                .filter(e -> e.getDifficulty().ordinal() <= fitnessLevel.ordinal())
                .toList();

        if (warmups.isEmpty() || cooldowns.isEmpty() || mainCandidates.isEmpty()) {
            throw new WorkoutPlanGenerationException(
                    "Not enough exercises available to build a workout. Please contact support.");
        }

        WorkoutPlan plan = new WorkoutPlan();
        plan.setUser(user);
        plan.setPlanDate(today);
        plan.setFitnessLevel(fitnessLevel);

        int sequence = 1;
        double totalDuration = 0;
        double totalCalories = 0;

        // 1. Warm-up (always first)
        Exercise warmup = warmups.get(ThreadLocalRandom.current().nextInt(warmups.size()));
        totalDuration += addItem(plan, warmup, WARMUP_MINUTES, sequence++);
        totalCalories += warmup.getCaloriesPerMinute() * WARMUP_MINUTES;

        // 2. Main exercises - pick distinct ones, no repeats, up to how many are available
        int mainCount = Math.min(MAIN_EXERCISE_COUNT.get(fitnessLevel), mainCandidates.size());
        List<Exercise> shuffled = new ArrayList<>(mainCandidates);
        Collections.shuffle(shuffled);

        for (int i = 0; i < mainCount; i++) {
            Exercise ex = shuffled.get(i);
            totalDuration += addItem(plan, ex, MAIN_EXERCISE_MINUTES, sequence++);
            totalCalories += ex.getCaloriesPerMinute() * MAIN_EXERCISE_MINUTES;
        }

        // 3. Cool-down (always last)
        Exercise cooldown = cooldowns.get(ThreadLocalRandom.current().nextInt(cooldowns.size()));
        totalDuration += addItem(plan, cooldown, COOLDOWN_MINUTES, sequence);
        totalCalories += cooldown.getCaloriesPerMinute() * COOLDOWN_MINUTES;

        plan.setTotalDurationMinutes(round(totalDuration));
        plan.setTotalCaloriesBurned(round(totalCalories));

        workoutPlanRepository.save(plan);

        return toResponse(plan);
    }

    public WorkoutPlanResponse getCurrentPlan(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        WorkoutPlan plan = workoutPlanRepository.findByUserAndPlanDate(user, LocalDate.now())
                .orElseThrow(() -> new WorkoutPlanNotFoundException(
                        "No workout plan found for today. Generate one first using POST /api/workout-plan/generate"));

        return toResponse(plan);
    }

    // Small helper: adds one exercise to the plan and returns its duration,
    // so the calling code can keep a running total without repeating itself.
    private double addItem(WorkoutPlan plan, Exercise exercise, double minutes, int sequence) {
        WorkoutPlanExercise item = new WorkoutPlanExercise();
        item.setExercise(exercise);
        item.setDurationMinutes(minutes);
        item.setSequenceOrder(sequence);
        plan.addItem(item);
        return minutes;
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private WorkoutPlanResponse toResponse(WorkoutPlan plan) {
        List<WorkoutPlanItemResponse> items = plan.getItems().stream()
                .sorted(Comparator.comparingInt(WorkoutPlanExercise::getSequenceOrder))
                .map(item -> new WorkoutPlanItemResponse(
                        item.getExercise().getName(),
                        item.getExercise().getMuscleGroup(),
                        item.getExercise().getCategory(),
                        item.getDurationMinutes(),
                        round(item.getExercise().getCaloriesPerMinute() * item.getDurationMinutes()),
                        item.getExercise().getInstructions(),
                        item.getSequenceOrder()
                ))
                .toList();

        return new WorkoutPlanResponse(
                plan.getPlanDate(),
                plan.getFitnessLevel(),
                plan.getTotalDurationMinutes(),
                plan.getTotalCaloriesBurned(),
                items
        );
    }
}
