package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.FitnessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class WorkoutPlanResponse {
    private LocalDate date;
    private FitnessLevel fitnessLevel;
    private Double totalDurationMinutes;
    private Double totalCaloriesBurned;
    private List<WorkoutPlanItemResponse> items;
}
