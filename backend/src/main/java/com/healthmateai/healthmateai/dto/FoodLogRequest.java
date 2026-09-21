package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.MealType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class FoodLogRequest {

    @NotNull(message = "Food ID is required")
    private Long foodId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Double quantity; // 1.0 = one serving

    @NotNull(message = "Meal type is required")
    private MealType mealType;
}
