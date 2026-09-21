package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class DailySummaryResponse {
    private LocalDate date;
    private Double totalCalories;
    private Double targetCalories;
    private Double remainingCalories;
    private Double totalProtein;
    private Double totalCarbs;
    private Double totalFat;
    private List<FoodLogResponse> logs;
}
