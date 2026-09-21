package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.ProfileRequest;
import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.entity.User;
import com.healthmateai.healthmateai.entity.UserProfile;
import com.healthmateai.healthmateai.repository.UserProfileRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final CalorieCalculationService calorieService;

    // Called when the user fills the onboarding form OR edits their profile later.
    // We check if a profile already exists for them - if yes, UPDATE it. If no, CREATE one.
    public ProfileResponse saveOrUpdateProfile(String userEmail, ProfileRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfile profile = profileRepository.findByUser(user)
                .orElse(new UserProfile());

        profile.setUser(user);
        profile.setAge(request.getAge());
        profile.setGender(request.getGender());
        profile.setHeightCm(request.getHeightCm());
        profile.setWeightKg(request.getWeightKg());
        profile.setTargetWeightKg(request.getTargetWeightKg());
        profile.setActivityLevel(request.getActivityLevel());
        profile.setGoal(request.getGoal());
        profile.setFitnessLevel(request.getFitnessLevel());
        profile.setDietPreference(request.getDietPreference());
        profile.setAllergies(request.getAllergies());

        profileRepository.save(profile);

        return buildResponseWithCalculations(profile);
    }

    public ProfileResponse getProfile(String userEmail) {
        UserProfile profile = profileRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Profile not found - please complete onboarding first"));

        return buildResponseWithCalculations(profile);
    }

    // This is the important part: every time we RETURN a profile, we calculate
    // fresh numbers based on their CURRENT weight/age/etc. Nothing is stored pre-calculated,
    // so it's always accurate even if they update their weight tomorrow.
    private ProfileResponse buildResponseWithCalculations(UserProfile profile) {
        double bmi = calorieService.calculateBMI(profile.getWeightKg(), profile.getHeightCm());
        String bmiCategory = calorieService.getBmiCategory(bmi);

        double bmr = calorieService.calculateBMR(
                profile.getWeightKg(), profile.getHeightCm(), profile.getAge(), profile.getGender());

        double tdee = calorieService.calculateTDEE(bmr, profile.getActivityLevel());

        double targetCalories = calorieService.calculateTargetCalories(
                tdee, profile.getGoal(), profile.getGender());

        double protein = calorieService.calculateProteinGrams(profile.getWeightKg());
        double fat = calorieService.calculateFatGrams(targetCalories);
        double carbs = calorieService.calculateCarbsGrams(targetCalories, protein, fat);

        return new ProfileResponse(
                profile.getAge(), profile.getGender(), profile.getHeightCm(), profile.getWeightKg(),
                profile.getTargetWeightKg(), profile.getActivityLevel(), profile.getGoal(),
                profile.getFitnessLevel(), profile.getDietPreference(), profile.getAllergies(),
                bmi, bmiCategory, bmr, tdee, targetCalories, protein, carbs, fat
        );
    }
}
