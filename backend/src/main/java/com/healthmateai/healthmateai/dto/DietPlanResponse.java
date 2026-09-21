package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class DietPlanResponse {
    private LocalDate date;
    private Double targetCalories;
    private Double totalCalories;
    private Double remainingCalories;
    private Double totalProtein;
    private Double totalCarbs;
    private Double totalFat;
    private List<DietPlanItemResponse> items;
}
