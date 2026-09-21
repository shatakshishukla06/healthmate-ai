package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.entity.ActivityLevel;
import com.healthmateai.healthmateai.entity.Gender;
import com.healthmateai.healthmateai.entity.Goal;
import org.springframework.stereotype.Service;

// This class ONLY does math - no database, no web stuff.
// Keeping calculation logic separate makes it easy to test and easy to explain in a viva.
@Service
public class CalorieCalculationService {

    // ---- 1. BMI ----
    // Formula: weight(kg) / height(m)^2
    public double calculateBMI(double weightKg, double heightCm) {
        double heightM = heightCm / 100.0;
        return round(weightKg / (heightM * heightM));
    }

    public String getBmiCategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal weight";
        if (bmi < 30) return "Overweight";
        return "Obese";
    }

    // ---- 2. BMR (Mifflin-St Jeor equation - the most widely trusted formula) ----
    // Male:   BMR = 10*weight + 6.25*height - 5*age + 5
    // Female: BMR = 10*weight + 6.25*height - 5*age - 161
    public double calculateBMR(double weightKg, double heightCm, int age, Gender gender) {
        double base = (10 * weightKg) + (6.25 * heightCm) - (5 * age);
        double bmr = (gender == Gender.MALE) ? base + 5 : base - 161;
        return round(bmr);
    }

    // ---- 3. TDEE (Total Daily Energy Expenditure) ----
    // BMR alone assumes you do NOTHING all day. TDEE adds your actual activity on top.
    public double calculateTDEE(double bmr, ActivityLevel activityLevel) {
        double multiplier = switch (activityLevel) {
            case SEDENTARY -> 1.2;
            case LIGHT -> 1.375;
            case MODERATE -> 1.55;
            case ACTIVE -> 1.725;
            case VERY_ACTIVE -> 1.9;
        };
        return round(bmr * multiplier);
    }

    // ---- 4. Goal-based target calories ----
    // Weight loss = eat a bit less than maintenance. Weight gain = eat a bit more.
    // We NEVER go below a safe floor - crash diets are not something we recommend.
    public double calculateTargetCalories(double tdee, Goal goal, Gender gender) {
        double target = switch (goal) {
            case WEIGHT_LOSS -> tdee - 500; // ~0.5kg/week loss, a safe, sustainable deficit
            case WEIGHT_GAIN -> tdee + 500; // ~0.5kg/week gain
            case MAINTAIN -> tdee;
        };

        double safeFloor = (gender == Gender.MALE) ? 1500 : 1200;
        return round(Math.max(target, safeFloor));
    }

    // ---- 5. Macronutrients ----
    // Protein: ~1.6g per kg of bodyweight (supports muscle, keeps you full)
    // Fat: 25% of total calories
    // Carbs: whatever calories are left over
    public double calculateProteinGrams(double weightKg) {
        return round(weightKg * 1.6);
    }

    public double calculateFatGrams(double targetCalories) {
        double fatCalories = targetCalories * 0.25;
        return round(fatCalories / 9); // fat has 9 calories per gram
    }

    public double calculateCarbsGrams(double targetCalories, double proteinGrams, double fatGrams) {
        double proteinCalories = proteinGrams * 4; // protein has 4 cal/gram
        double fatCalories = fatGrams * 9;
        double remainingCalories = targetCalories - proteinCalories - fatCalories;
        return round(Math.max(remainingCalories, 0) / 4); // carbs also 4 cal/gram
    }

    // Rounds to 1 decimal place so numbers look clean, e.g. 1847.3 instead of 1847.28571
    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
