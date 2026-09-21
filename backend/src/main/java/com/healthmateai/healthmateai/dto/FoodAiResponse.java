package com.healthmateai.healthmateai.dto;

import java.util.List;

public record FoodAiResponse(
        String foodName,
        String description,
        Double estimatedCalories,
        Double protein,
        Double carbs,
        Double fat,
        Double fiber,
        String goalFit,
        List<String> healthNotes,
        List<String> suggestions,
        List<Alternative> betterAlternatives,
        Long matchedFoodId,
        String matchedFoodName
) {
    public record Alternative(String name, String reason) {}
}
