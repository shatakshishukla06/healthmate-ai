package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.ActivityLevel;
import com.healthmateai.healthmateai.entity.FitnessLevel;
import com.healthmateai.healthmateai.entity.Gender;
import com.healthmateai.healthmateai.entity.Goal;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProfileRequest {

    @NotNull(message = "Age is required")
    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 100, message = "Age must be realistic")
    private Integer age;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotNull(message = "Height is required")
    @Positive(message = "Height must be a positive number")
    @Max(value = 250, message = "Height must be realistic (up to 250cm)")
    private Double heightCm;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be a positive number")
    @Max(value = 300, message = "Weight must be realistic (up to 300kg)")
    private Double weightKg;

    private Double targetWeightKg; // optional

    @NotNull(message = "Activity level is required")
    private ActivityLevel activityLevel;

    @NotNull(message = "Goal is required")
    private Goal goal;

    private FitnessLevel fitnessLevel;
    private String dietPreference;
    private String allergies;
}
