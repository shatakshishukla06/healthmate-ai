package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.DailySummaryResponse;
import com.healthmateai.healthmateai.dto.FoodLogRequest;
import com.healthmateai.healthmateai.dto.FoodLogResponse;
import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.entity.Food;
import com.healthmateai.healthmateai.entity.FoodLog;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.repository.FoodLogRepository;
import com.healthmateai.healthmateai.repository.FoodRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodLogService {

    private final FoodLogRepository foodLogRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService; // to get their target calories

    public FoodLogResponse logFood(String userEmail, FoodLogRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Food food = foodRepository.findById(request.getFoodId())
                .orElseThrow(() -> new RuntimeException("Food not found"));

        FoodLog log = new FoodLog();
        log.setUser(user);
        log.setFood(food);
        log.setQuantity(request.getQuantity());
        log.setMealType(request.getMealType());
        log.setLoggedDate(LocalDate.now());

        foodLogRepository.save(log);

        return toResponse(log);
    }

    public DailySummaryResponse getTodaySummary(String userEmail) {
        return getSummaryForDate(userEmail, LocalDate.now());
    }

    public DailySummaryResponse getSummaryForDate(String userEmail, LocalDate date) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<FoodLog> logs = foodLogRepository.findByUserAndLoggedDate(user, date);

        double totalCalories = 0, totalProtein = 0, totalCarbs = 0, totalFat = 0;
        List<FoodLogResponse> logResponses = logs.stream().map(this::toResponse).toList();

        for (FoodLogResponse r : logResponses) {
            totalCalories += r.getCalories();
            totalProtein += r.getProtein();
            totalCarbs += r.getCarbs();
            totalFat += r.getFat();
        }

        // Try to get their real target from Phase 2. If they haven't done onboarding
        // yet, fall back to a generic 2000 kcal so this endpoint never crashes.
        double targetCalories = 2000.0;
        try {
            ProfileResponse profile = profileService.getProfile(userEmail);
            targetCalories = profile.getTargetCalories();
        } catch (RuntimeException ignored) {
            // no profile yet - use the default above
        }

        double remaining = Math.max(targetCalories - totalCalories, 0);

        return new DailySummaryResponse(
                date, round(totalCalories), round(targetCalories), round(remaining),
                round(totalProtein), round(totalCarbs), round(totalFat), logResponses
        );
    }

    // This is the key calculation: Food nutrition values are PER SERVING.
    // We multiply by however many servings (quantity) the user actually logged.
    private FoodLogResponse toResponse(FoodLog log) {
        Food food = log.getFood();
        double qty = log.getQuantity();

        return new FoodLogResponse(
                log.getId(),
                food.getName(),
                log.getMealType(),
                qty,
                round(food.getCalories() * qty),
                round(food.getProtein() * qty),
                round(food.getCarbs() * qty),
                round(food.getFat() * qty),
                log.getLoggedDate()
        );
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
