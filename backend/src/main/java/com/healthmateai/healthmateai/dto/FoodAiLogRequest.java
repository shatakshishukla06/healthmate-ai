package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.MealType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FoodAiLogRequest {
    @NotBlank
    private String foodName;
    private Double estimatedCalories;
    private Double protein;
    private Double carbs;
    private Double fat;
    private Double fiber;
    private Double quantity;
    private MealType mealType;
}
