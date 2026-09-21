package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProgressSummaryResponse {
    private Double currentWeight;
    private Double startingWeight;
    private Double targetWeight;
    private Double weightChangeKg;       // negative = lost weight, positive = gained
    private Double progressPercentage;   // null if no target set, otherwise 0-100

    private Integer totalWeightEntriesLogged;

    // Last 7 days summary, built from EXISTING Phase 3 & 5 data - nothing new stored.
    private Double avgDailyCaloriesLast7Days;   // null if no food logs in that window
    private Integer workoutPlansGeneratedLast7Days;
    private Double totalCaloriesBurnedLast7Days;
}
