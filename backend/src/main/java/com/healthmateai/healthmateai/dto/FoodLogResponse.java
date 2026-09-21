package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.MealType;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class FoodLogResponse {
    private Long id;
    private String foodName;
    private MealType mealType;
    private Double quantity;
    private Double calories; // already multiplied by quantity - ready to display
    private Double protein;
    private Double carbs;
    private Double fat;
    private LocalDate loggedDate;
}
