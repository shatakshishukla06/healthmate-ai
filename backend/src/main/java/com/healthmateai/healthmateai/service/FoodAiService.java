package com.healthmateai.healthmateai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthmateai.healthmateai.dto.FoodAiRequest;
import com.healthmateai.healthmateai.dto.FoodAiResponse;
import com.healthmateai.healthmateai.dto.FoodAiLogRequest;
import com.healthmateai.healthmateai.dto.FoodLogRequest;
import com.healthmateai.healthmateai.dto.FoodLogResponse;
import com.healthmateai.healthmateai.entity.MealType;
import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.entity.Food;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.repository.FoodRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import com.healthmateai.healthmateai.service.ai.AiProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class FoodAiService {

    private final AiProvider aiProvider;
    private final ProfileService profileService;
    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final ObjectMapper objectMapper;
    private final FoodLogService foodLogService;

    private static final String SYSTEM_PROMPT = """
            You are Smart Food AI inside HealthMate AI, a nutrition and wellness application.
            Analyze the user's described food, meal, or ingredients and provide a practical nutrition estimate.
            This is an estimate, not a laboratory measurement. Never diagnose medical conditions.
            Never recommend extreme calorie restriction or unsafe eating behavior.
            Respect the user's stated diet preference and allergies.
            Use the user's goal and nutrition targets to explain whether the meal fits their goal.
            Return ONLY one valid JSON object. Do not use markdown, code fences, or extra text.

            Required JSON shape:
            {
              "foodName":"string",
              "description":"short string",
              "estimatedCalories":0,
              "protein":0,
              "carbs":0,
              "fat":0,
              "fiber":0,
              "goalFit":"GOOD|OKAY|LIMIT",
              "healthNotes":["short note"],
              "suggestions":["short suggestion"],
              "betterAlternatives":[{"name":"string","reason":"string"}]
            }
            Nutrition numbers must be numeric and represent the whole described portion/meal.
            Keep arrays short: maximum 3 items each.
            """;

    public FoodAiResponse analyze(String userEmail, FoodAiRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProfileResponse profile = null;
        try {
            profile = profileService.getProfile(userEmail);
        } catch (RuntimeException ignored) {
            // User may not have completed onboarding; AI can still analyze the food.
        }

        String profileContext = profile == null ? "No profile available." : String.format(
                "Goal: %s; Target calories/day: %.0f; Protein target/day: %.0fg; Diet: %s; Allergies: %s",
                profile.getGoal(), safe(profile.getTargetCalories()), safe(profile.getProteinGrams()),
                safeText(profile.getDietPreference()), safeText(profile.getAllergies())
        );

        List<Food> matches = findRelevantFoods(request.getInput());
        String databaseContext = matches.isEmpty()
                ? "No close food found in the local nutrition database. Estimate from the described portion."
                : "Possible local database matches (use only as reference; do not invent IDs): " +
                  matches.stream().map(f -> f.getName() + " - " + f.getCalories() + " kcal, " +
                          f.getProtein() + "g protein per serving (" + f.getServingDescription() + ")").toList();

        String prompt = SYSTEM_PROMPT + "\n\nUSER PROFILE:\n" + profileContext +
                "\n\nLOCAL FOOD DATABASE:\n" + databaseContext +
                "\n\nUSER FOOD INPUT:\n" + request.getInput();

        String raw = aiProvider.generateReply(prompt, request.getInput());
        FoodAiResponse aiResponse = parse(raw);

        Food matched = matches.stream().findFirst().orElse(null);
        return new FoodAiResponse(
                aiResponse.foodName(), aiResponse.description(), aiResponse.estimatedCalories(),
                aiResponse.protein(), aiResponse.carbs(), aiResponse.fat(), aiResponse.fiber(),
                normalizeGoalFit(aiResponse.goalFit()),
                safeList(aiResponse.healthNotes()), safeList(aiResponse.suggestions()),
                safeAlternatives(aiResponse.betterAlternatives()),
                matched != null ? matched.getId() : null,
                matched != null ? matched.getName() : null
        );
    }


    public FoodLogResponse logAnalyzedFood(String userEmail, FoodAiLogRequest request) {
        if (request.getFoodName() == null || request.getFoodName().isBlank()) {
            throw new IllegalArgumentException("Food name is required.");
        }

        // Reuse an existing exact food when possible; otherwise create a nutrition
        // database entry from the AI estimate so the normal FoodLog calculation
        // pipeline can be used.
        String requestedName = request.getFoodName().trim();
        Food food = foodRepository.findAll().stream()
                .filter(f -> f.getName() != null && f.getName().equalsIgnoreCase(requestedName))
                .findFirst()
                .orElseGet(() -> foodRepository.save(new Food(
                        null,
                        requestedName,
                        "1 AI-estimated portion",
                        safeNumber(request.getEstimatedCalories()),
                        safeNumber(request.getProtein()),
                        safeNumber(request.getCarbs()),
                        safeNumber(request.getFat()),
                        safeNumber(request.getFiber()),
                        true,
                        "BREAKFAST,LUNCH,SNACK,DINNER"
                )));

        FoodLogRequest logRequest = new FoodLogRequest();
        logRequest.setFoodId(food.getId());
        logRequest.setQuantity(request.getQuantity() == null || request.getQuantity() <= 0 ? 1.0 : request.getQuantity());
        logRequest.setMealType(request.getMealType() == null ? MealType.SNACK : request.getMealType());

        return foodLogService.logFood(userEmail, logRequest);
    }

    private List<Food> findRelevantFoods(String input) {
        String normalized = input.toLowerCase(Locale.ROOT);
        return foodRepository.findAll().stream()
                .filter(f -> f.getName() != null && normalized.contains(f.getName().toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparingInt((Food f) -> f.getName().length()).reversed())
                .limit(3)
                .toList();
    }

    private FoodAiResponse parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("The AI returned an empty food analysis.");
        }
        String json = raw.trim();
        if (json.startsWith("```")) {
            json = json.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "").trim();
        }
        try {
            return objectMapper.readValue(json, FoodAiResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("The AI returned an invalid food analysis. Please try again.");
        }
    }

    private String normalizeGoalFit(String value) {
        if (value == null) return "OKAY";
        String v = value.toUpperCase(Locale.ROOT);
        return switch (v) {
            case "GOOD", "OKAY", "LIMIT" -> v;
            default -> "OKAY";
        };
    }

    private List<String> safeList(List<String> list) {
        return list == null ? List.of() : list.stream().filter(x -> x != null && !x.isBlank()).limit(3).toList();
    }

    private List<FoodAiResponse.Alternative> safeAlternatives(List<FoodAiResponse.Alternative> list) {
        return list == null ? List.of() : list.stream().filter(x -> x != null && x.name() != null && !x.name().isBlank()).limit(3).toList();
    }

    private double safe(Double value) { return value == null ? 0 : value; }
    private double safeNumber(Double value) { return value == null || value < 0 ? 0 : value; }
    private String safeText(String value) { return value == null || value.isBlank() ? "Not specified" : value; }
}
