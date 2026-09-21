package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.ExerciseCategory;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WorkoutPlanItemResponse {
    private String exerciseName;
    private String muscleGroup;
    private ExerciseCategory category;
    private Double durationMinutes;
    private Double caloriesBurned;
    private String instructions;
    private Integer sequenceOrder;
}
