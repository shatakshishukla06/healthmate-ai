package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.DietPlanItemResponse;
import com.healthmateai.healthmateai.dto.DietPlanResponse;
import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.entity.*;
import com.healthmateai.healthmateai.exception.DietPlanGenerationException;
import com.healthmateai.healthmateai.exception.DietPlanNotFoundException;
import com.healthmateai.healthmateai.repository.DietPlanRepository;
import com.healthmateai.healthmateai.repository.FoodRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class DietPlanService {

    private final DietPlanRepository dietPlanRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    private static final Map<MealType, Double> MEAL_CALORIE_SPLIT = Map.of(
            MealType.BREAKFAST, 0.25,
            MealType.LUNCH, 0.35,
            MealType.SNACK, 0.15,
            MealType.DINNER, 0.25
    );

    private static final Map<String, List<String>> ALLERGEN_SYNONYMS = Map.of(
            "dairy", List.of("milk", "paneer", "curd"),
            "milk", List.of("milk", "paneer", "curd"),
            "nuts", List.of("almond"),
            "nut", List.of("almond"),
            "egg", List.of("egg"),
            "eggs", List.of("egg")
    );

    public DietPlanResponse generatePlan(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProfileResponse profile;
        try {
            profile = profileService.getProfile(userEmail);
        } catch (RuntimeException ex) {
            throw new DietPlanGenerationException(
                    "Please complete your profile first - we need your age, weight, height and goal to build a plan.");
        }

        Double targetCalories = profile.getTargetCalories();
        if (targetCalories == null || targetCalories <= 0) {
            throw new DietPlanGenerationException("Could not determine your target calories. Please check your profile.");
        }

        LocalDate today = LocalDate.now();
        dietPlanRepository.findByUserAndPlanDate(user, today)
                .ifPresent(dietPlanRepository::delete);

        List<Food> allFoods = foodRepository.findAll();
        List<Food> allowedFoods = filterByDietPreference(allFoods, profile.getDietPreference());
        allowedFoods = filterByAllergies(allowedFoods, profile.getAllergies());

        if (allowedFoods.isEmpty()) {
            throw new DietPlanGenerationException(
                    "No foods match your diet preference and allergy settings. Please review them in your profile.");
        }

        DietPlan plan = new DietPlan();
        plan.setUser(user);
        plan.setPlanDate(today);
        plan.setTargetCalories(targetCalories);

        double totalCalories = 0, totalProtein = 0, totalCarbs = 0, totalFat = 0;

        for (Map.Entry<MealType, Double> entry : MEAL_CALORIE_SPLIT.entrySet()) {
            MealType mealType = entry.getKey();
            double mealCalorieTarget = targetCalories * entry.getValue();

            List<Food> candidates = allowedFoods.stream()
                    .filter(f -> f.getSuitableMeals() != null
                            && f.getSuitableMeals().contains(mealType.name()))
                    .toList();

            if (candidates.isEmpty()) {
                throw new DietPlanGenerationException(
                        "No suitable foods found for " + mealType.name()
                                + " with your current diet preference/allergies. Try adjusting them in your profile.");
            }

            Food chosen = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));

            double rawQuantity = mealCalorieTarget / chosen.getCalories();
            double quantity = roundQuantity(rawQuantity);

            DietPlanItem item = new DietPlanItem();
            item.setFood(chosen);
            item.setMealType(mealType);
            item.setQuantity(quantity);
            plan.addItem(item);

            totalCalories += chosen.getCalories() * quantity;
            totalProtein += chosen.getProtein() * quantity;
            totalCarbs += chosen.getCarbs() * quantity;
            totalFat += chosen.getFat() * quantity;
        }

        plan.setTotalCalories(round(totalCalories));
        plan.setTotalProtein(round(totalProtein));
        plan.setTotalCarbs(round(totalCarbs));
        plan.setTotalFat(round(totalFat));

        dietPlanRepository.save(plan);

        return toResponse(plan);
    }

    public DietPlanResponse getCurrentPlan(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DietPlan plan = dietPlanRepository.findByUserAndPlanDate(user, LocalDate.now())
                .orElseThrow(() -> new DietPlanNotFoundException(
                        "No diet plan found for today. Generate one first using POST /api/diet-plan/generate"));

        return toResponse(plan);
    }

    private List<Food> filterByDietPreference(List<Food> foods, String dietPreference) {
        if (dietPreference == null || dietPreference.isBlank()) {
            return foods;
        }
        String pref = dietPreference.trim().toUpperCase();

        return switch (pref) {
            case "VEGETARIAN" -> foods.stream().filter(Food::getVegetarian).toList();
            case "VEGAN" -> foods.stream()
                    .filter(f -> f.getVegetarian() && !isDairy(f))
                    .toList();
            case "EGGETARIAN" -> foods.stream()
                    .filter(f -> f.getVegetarian() || f.getName().toLowerCase().contains("egg"))
                    .toList();
            default -> foods;
        };
    }

    private boolean isDairy(Food f) {
        String n = f.getName().toLowerCase();
        return n.contains("milk") || n.contains("paneer") || n.contains("curd");
    }

    private List<Food> filterByAllergies(List<Food> foods, String allergiesText) {
        if (allergiesText == null || allergiesText.isBlank()
                || allergiesText.trim().equalsIgnoreCase("none")) {
            return foods;
        }

        List<String> terms = Arrays.stream(allergiesText.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        return foods.stream().filter(food -> {
            String name = food.getName().toLowerCase();
            for (String term : terms) {
                if (name.contains(term)) return false;
                for (String synonym : ALLERGEN_SYNONYMS.getOrDefault(term, List.of())) {
                    if (name.contains(synonym)) return false;
                }
            }
            return true;
        }).toList();
    }

    private double roundQuantity(double raw) {
        double rounded = Math.round(raw * 2) / 2.0;
        return Math.max(0.5, Math.min(rounded, 3.0));
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private DietPlanResponse toResponse(DietPlan plan) {
        List<DietPlanItemResponse> items = plan.getItems().stream()
                .map(item -> new DietPlanItemResponse(
                        item.getFood().getName(),
                        item.getMealType(),
                        item.getQuantity(),
                        round(item.getFood().getCalories() * item.getQuantity()),
                        round(item.getFood().getProtein() * item.getQuantity()),
                        round(item.getFood().getCarbs() * item.getQuantity()),
                        round(item.getFood().getFat() * item.getQuantity())
                ))
                .toList();

        double remaining = Math.max(plan.getTargetCalories() - plan.getTotalCalories(), 0);

        return new DietPlanResponse(
                plan.getPlanDate(),
                plan.getTargetCalories(),
                plan.getTotalCalories(),
                round(remaining),
                plan.getTotalProtein(),
                plan.getTotalCarbs(),
                plan.getTotalFat(),
                items
        );
    }
}
