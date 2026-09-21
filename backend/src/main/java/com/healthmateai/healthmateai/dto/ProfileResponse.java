package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.*;
import lombok.AllArgsConstructor;
import lombok.Data;

// This is what we send BACK - the profile data PLUS all the calculated numbers,
// so the frontend never has to do any math itself.
@Data
@AllArgsConstructor
public class ProfileResponse {
    private Integer age;
    private Gender gender;
    private Double heightCm;
    private Double weightKg;
    private Double targetWeightKg;
    private ActivityLevel activityLevel;
    private Goal goal;
    private FitnessLevel fitnessLevel;
    private String dietPreference;
    private String allergies;

    // calculated fields
    private Double bmi;
    private String bmiCategory;
    private Double bmr;
    private Double tdee;
    private Double targetCalories;
    private Double proteinGrams;
    private Double carbsGrams;
    private Double fatGrams;
}
