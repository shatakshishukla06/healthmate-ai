package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.MealType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DietPlanItemResponse {
    private String foodName;
    private MealType mealType;
    private Double quantity;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
}
