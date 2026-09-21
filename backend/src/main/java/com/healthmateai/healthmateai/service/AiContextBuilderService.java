package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.*;
import org.springframework.stereotype.Service;

// This class's ONLY job is turning your existing HealthMate data into a plain-English
// paragraph the AI can read. It never talks to the AI itself, and it never fails hard -
// if a piece of data isn't available (e.g. no diet plan generated yet), it's just skipped.
@Service
public class AiContextBuilderService {

    private final ProfileService profileService;
    private final FoodLogService foodLogService;
    private final DietPlanService dietPlanService;
    private final WorkoutPlanService workoutPlanService;
    private final ProgressService progressService;

    public AiContextBuilderService(ProfileService profileService, FoodLogService foodLogService,
                                    DietPlanService dietPlanService, WorkoutPlanService workoutPlanService,
                                    ProgressService progressService) {
        this.profileService = profileService;
        this.foodLogService = foodLogService;
        this.dietPlanService = dietPlanService;
        this.workoutPlanService = workoutPlanService;
        this.progressService = progressService;
    }

    public record ContextResult(String text, boolean contextUsed) {}

    public ContextResult buildContext(String userEmail) {
        StringBuilder sb = new StringBuilder();
        boolean foundAnything = false;

        // 1. Profile (age, weight, goal, diet preference, allergies, calorie target)
        try {
            ProfileResponse profile = profileService.getProfile(userEmail);
            sb.append("User profile: ")
                    .append(profile.getAge()).append(" year old, ")
                    .append(profile.getGender()).append(", height ")
                    .append(profile.getHeightCm()).append("cm, weight ")
                    .append(profile.getWeightKg()).append("kg");
            if (profile.getTargetWeightKg() != null) {
                sb.append(" (target weight ").append(profile.getTargetWeightKg()).append("kg)");
            }
            sb.append(". Goal: ").append(profile.getGoal())
                    .append(". Activity level: ").append(profile.getActivityLevel())
                    .append(". Fitness level: ").append(profile.getFitnessLevel())
                    .append(". Diet preference: ").append(nullSafe(profile.getDietPreference(), "not specified"))
                    .append(". Allergies: ").append(nullSafe(profile.getAllergies(), "none listed"))
                    .append(". Daily calorie target: ").append(profile.getTargetCalories()).append(" kcal")
                    .append(" (protein ").append(profile.getProteinGrams()).append("g, carbs ")
                    .append(profile.getCarbsGrams()).append("g, fat ").append(profile.getFatGrams()).append("g).\n");
            foundAnything = true;
        } catch (RuntimeException ignored) {
            sb.append("User has not completed their profile yet.\n");
        }

        // 2. Today's food log so far
        try {
            DailySummaryResponse today = foodLogService.getTodaySummary(userEmail);
            sb.append("Today so far: ").append(today.getTotalCalories()).append(" kcal eaten out of ")
                    .append(today.getTargetCalories()).append(" kcal target (")
                    .append(today.getRemainingCalories()).append(" kcal remaining).\n");
            foundAnything = true;
        } catch (RuntimeException ignored) {
            // no food logged today - fine, just skip this section
        }

        // 3. Current diet plan
        try {
            DietPlanResponse dietPlan = dietPlanService.getCurrentPlan(userEmail);
            sb.append("Today's diet plan: ");
            dietPlan.getItems().forEach(item ->
                    sb.append(item.getMealType()).append(" - ").append(item.getFoodName())
                            .append(" (").append(item.getQuantity()).append(" serving(s)); "));
            sb.append("\n");
            foundAnything = true;
        } catch (RuntimeException ignored) {
            // no diet plan generated yet
        }

        // 4. Current workout plan
        try {
            WorkoutPlanResponse workoutPlan = workoutPlanService.getCurrentPlan(userEmail);
            sb.append("Today's workout plan (").append(workoutPlan.getTotalDurationMinutes()).append(" min total): ");
            workoutPlan.getItems().forEach(item ->
                    sb.append(item.getExerciseName()).append(" (").append(item.getCategory()).append("); "));
            sb.append("\n");
            foundAnything = true;
        } catch (RuntimeException ignored) {
            // no workout plan generated yet
        }

        // 5. Progress summary
        try {
            ProgressSummaryResponse progress = progressService.getProgressSummary(userEmail);
            sb.append("Progress: current weight ").append(progress.getCurrentWeight())
                    .append("kg, started at ").append(progress.getStartingWeight())
                    .append("kg (change: ").append(progress.getWeightChangeKg()).append("kg)");
            if (progress.getProgressPercentage() != null) {
                sb.append(", ").append(progress.getProgressPercentage()).append("% of the way to their target");
            }
            sb.append(".\n");
            foundAnything = true;
        } catch (RuntimeException ignored) {
            // no progress data yet
        }

        return new ContextResult(sb.toString(), foundAnything);
    }

    private String nullSafe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
