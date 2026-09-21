package com.healthmateai.healthmateai.config;

import com.healthmateai.healthmateai.entity.Exercise;
import com.healthmateai.healthmateai.entity.ExerciseCategory;
import com.healthmateai.healthmateai.entity.FitnessLevel;
import com.healthmateai.healthmateai.entity.Food;
import com.healthmateai.healthmateai.repository.ExerciseRepository;
import com.healthmateai.healthmateai.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final FoodRepository foodRepository;
    private final ExerciseRepository exerciseRepository;

    @Override
    public void run(String... args) {
        seedFoods();
        seedExercises();
    }

    // EXPANDED for final completion pass: 20 -> 63 foods across staples, vegetarian
    // protein, non-vegetarian protein, snacks, seeds, fruits, and vegetables.
    // Nutrition values are standard reference estimates per the stated serving size.
    private void seedFoods() {
        if (foodRepository.count() > 0) {
            return;
        }

        foodRepository.saveAll(java.util.List.of(
            // ---- Indian staples ----
            new Food(null, "Roti", "1 medium (40g)", 120.0, 3.0, 18.0, 3.7, 3.0, true, "LUNCH,DINNER"),
            new Food(null, "Rice (cooked)", "1 cup (150g)", 205.0, 4.3, 45.0, 0.4, 0.6, true, "LUNCH,DINNER"),
            new Food(null, "Brown rice (cooked)", "1 cup (195g)", 216.0, 5.0, 45.0, 1.8, 3.5, true, "LUNCH,DINNER"),
            new Food(null, "Dal (cooked)", "1 cup (200g)", 230.0, 18.0, 40.0, 0.8, 15.0, true, "LUNCH,DINNER"),
            new Food(null, "Moong dal (cooked)", "1 cup (200g)", 210.0, 14.0, 38.0, 0.8, 15.0, true, "LUNCH,DINNER"),
            new Food(null, "Black gram (urad dal, cooked)", "1 cup (200g)", 220.0, 14.0, 38.0, 1.0, 10.0, true, "LUNCH,DINNER"),
            new Food(null, "Rajma (cooked)", "1 cup (180g)", 220.0, 15.0, 40.0, 0.9, 11.0, true, "LUNCH,DINNER"),
            new Food(null, "Chole (cooked)", "1 cup (180g)", 270.0, 14.5, 45.0, 4.0, 12.0, true, "LUNCH,DINNER"),
            new Food(null, "Khichdi", "1 bowl (250g)", 220.0, 8.0, 40.0, 4.0, 3.0, true, "LUNCH,DINNER"),
            new Food(null, "Poha", "1 plate (150g)", 250.0, 4.0, 45.0, 6.0, 2.0, true, "BREAKFAST"),
            new Food(null, "Upma", "1 plate (150g)", 230.0, 5.0, 35.0, 8.0, 2.0, true, "BREAKFAST"),
            new Food(null, "Idli", "2 pieces (80g)", 78.0, 2.0, 16.0, 0.4, 0.5, true, "BREAKFAST"),
            new Food(null, "Dosa (plain)", "1 piece (80g)", 133.0, 2.7, 22.0, 3.7, 1.0, true, "BREAKFAST"),
            new Food(null, "Paratha (plain)", "1 medium (60g)", 210.0, 4.0, 28.0, 9.0, 2.0, true, "BREAKFAST"),
            new Food(null, "Oats (dry)", "1 cup (80g)", 300.0, 10.0, 54.0, 5.0, 8.0, true, "BREAKFAST"),

            // ---- Vegetarian protein ----
            new Food(null, "Paneer", "100g", 265.0, 18.0, 3.4, 20.0, 0.0, true, "LUNCH,DINNER,SNACK"),
            new Food(null, "Tofu", "100g", 76.0, 8.0, 1.9, 4.8, 0.3, true, "LUNCH,DINNER,SNACK"),
            new Food(null, "Soy chunks (dry)", "30g", 100.0, 15.0, 8.0, 0.5, 5.0, true, "LUNCH,DINNER"),
            new Food(null, "Soya granules (dry)", "30g", 100.0, 16.0, 7.0, 0.5, 5.0, true, "LUNCH,DINNER"),
            new Food(null, "Curd", "100g", 60.0, 3.5, 4.7, 3.3, 0.0, true, "BREAKFAST,LUNCH,DINNER,SNACK"),
            new Food(null, "Greek yogurt", "100g", 97.0, 9.0, 3.6, 5.0, 0.0, true, "BREAKFAST,SNACK"),
            new Food(null, "Milk", "1 cup (240ml)", 150.0, 8.0, 12.0, 8.0, 0.0, true, "BREAKFAST,SNACK"),
            new Food(null, "Sprouts (mixed)", "1 cup (100g)", 30.0, 3.0, 6.0, 0.2, 3.0, true, "LUNCH,SNACK"),
            new Food(null, "Boiled chana (chickpeas)", "1 cup (165g)", 210.0, 11.0, 35.0, 3.5, 10.0, true, "LUNCH,SNACK"),

            // ---- Non-vegetarian protein ----
            new Food(null, "Boiled egg", "1 large", 78.0, 6.3, 0.6, 5.3, 0.0, false, "BREAKFAST,SNACK"),
            new Food(null, "Egg whites", "2 large", 34.0, 7.2, 0.5, 0.1, 0.0, false, "BREAKFAST,SNACK"),
            new Food(null, "Chicken breast (cooked)", "100g", 165.0, 31.0, 0.0, 3.6, 0.0, false, "LUNCH,DINNER"),
            new Food(null, "Chicken leg (cooked)", "100g", 172.0, 24.0, 0.0, 8.0, 0.0, false, "LUNCH,DINNER"),
            new Food(null, "Chicken curry", "1 cup (200g)", 280.0, 22.0, 8.0, 17.0, 1.5, false, "LUNCH,DINNER"),
            new Food(null, "Chicken biryani", "1 plate (250g)", 400.0, 18.0, 55.0, 12.0, 2.0, false, "LUNCH,DINNER"),
            new Food(null, "Fish curry", "1 cup (200g)", 220.0, 24.0, 6.0, 10.0, 1.0, false, "LUNCH,DINNER"),
            new Food(null, "Grilled fish", "100g", 140.0, 26.0, 0.0, 3.5, 0.0, false, "LUNCH,DINNER"),

            // ---- Snacks ----
            new Food(null, "Roasted chana", "30g", 120.0, 7.0, 20.0, 2.0, 5.0, true, "SNACK"),
            new Food(null, "Makhana (foxnuts, roasted)", "30g", 105.0, 3.5, 21.0, 0.6, 2.0, true, "SNACK"),
            new Food(null, "Almonds", "10 pieces (12g)", 70.0, 2.6, 2.5, 6.0, 1.5, true, "SNACK"),
            new Food(null, "Peanuts", "30g", 170.0, 7.7, 5.0, 14.7, 2.4, true, "SNACK"),
            new Food(null, "Walnuts", "30g (7 halves)", 196.0, 4.6, 4.1, 19.6, 2.0, true, "SNACK"),
            new Food(null, "Protein bar", "1 bar (40g)", 180.0, 15.0, 18.0, 6.0, 3.0, true, "SNACK"),

            // ---- Seeds ----
            new Food(null, "Chia seeds", "1 tbsp (12g)", 58.0, 2.0, 5.0, 3.7, 5.0, true, "BREAKFAST,SNACK"),
            new Food(null, "Flax seeds", "1 tbsp (10g)", 55.0, 1.9, 3.0, 4.3, 2.8, true, "BREAKFAST,SNACK"),
            new Food(null, "Pumpkin seeds", "30g", 165.0, 8.5, 4.5, 14.0, 1.8, true, "SNACK"),
            new Food(null, "Sunflower seeds", "30g", 175.0, 6.0, 6.0, 15.5, 2.4, true, "SNACK"),
            new Food(null, "Sesame seeds", "1 tbsp (9g)", 52.0, 1.6, 2.1, 4.5, 1.1, true, "SNACK"),

            // ---- Fruits ----
            new Food(null, "Banana", "1 medium (120g)", 105.0, 1.3, 27.0, 0.4, 3.1, true, "BREAKFAST,SNACK"),
            new Food(null, "Apple", "1 medium (180g)", 95.0, 0.5, 25.0, 0.3, 4.4, true, "BREAKFAST,SNACK"),
            new Food(null, "Orange", "1 medium (130g)", 62.0, 1.2, 15.5, 0.2, 3.1, true, "BREAKFAST,SNACK"),
            new Food(null, "Guava", "1 medium (100g)", 68.0, 2.6, 14.0, 1.0, 5.4, true, "BREAKFAST,SNACK"),
            new Food(null, "Papaya", "1 cup cubed (145g)", 62.0, 0.7, 16.0, 0.4, 2.5, true, "BREAKFAST,SNACK"),
            new Food(null, "Watermelon", "1 cup (150g)", 46.0, 0.9, 11.5, 0.2, 0.6, true, "SNACK"),
            new Food(null, "Mango", "1 cup sliced (165g)", 99.0, 1.4, 25.0, 0.6, 2.6, true, "BREAKFAST,SNACK"),
            new Food(null, "Pomegranate", "1 cup arils (174g)", 144.0, 2.9, 32.5, 2.0, 7.0, true, "SNACK"),
            new Food(null, "Grapes", "1 cup (150g)", 104.0, 1.1, 27.0, 0.2, 1.4, true, "SNACK"),

            // ---- Vegetables ----
            new Food(null, "Mixed vegetables (cooked)", "1 cup (150g)", 90.0, 3.0, 15.0, 2.0, 5.0, true, "LUNCH,DINNER"),
            new Food(null, "Spinach (cooked)", "1 cup (180g)", 41.0, 5.0, 6.8, 0.5, 4.3, true, "LUNCH,DINNER"),
            new Food(null, "Bhindi (okra, cooked)", "1 cup (160g)", 90.0, 3.0, 10.0, 5.0, 4.0, true, "LUNCH,DINNER"),
            new Food(null, "Cauliflower sabzi", "1 cup (155g)", 110.0, 3.0, 10.0, 7.0, 3.0, true, "LUNCH,DINNER"),
            new Food(null, "Cabbage (cooked)", "1 cup (150g)", 80.0, 2.0, 9.0, 4.0, 3.0, true, "LUNCH,DINNER"),
            new Food(null, "Carrot (raw)", "1 medium (60g)", 25.0, 0.6, 6.0, 0.1, 1.7, true, "SNACK"),
            new Food(null, "Cucumber", "1 cup sliced (120g)", 16.0, 0.7, 3.8, 0.1, 0.5, true, "SNACK"),
            new Food(null, "Tomato", "1 medium (120g)", 22.0, 1.1, 4.8, 0.2, 1.5, true, "SNACK"),
            new Food(null, "Boiled potato", "1 medium (170g)", 160.0, 4.3, 37.0, 0.2, 3.8, true, "LUNCH,DINNER"),
            new Food(null, "Sweet potato (boiled)", "1 medium (150g)", 135.0, 2.4, 31.0, 0.1, 4.0, true, "LUNCH,DINNER,SNACK"),
            new Food(null, "Baingan bharta", "1 cup (150g)", 95.0, 2.0, 10.0, 5.5, 4.0, true, "LUNCH,DINNER")
        ));

        System.out.println("Seeded " + foodRepository.count() + " foods into the database.");
    }

    private void seedExercises() {
        if (exerciseRepository.count() > 0) {
            return;
        }

        exerciseRepository.saveAll(java.util.List.of(
            new Exercise(null, "Marching in place", "Full Body", FitnessLevel.BEGINNER, ExerciseCategory.WARMUP,
                    4.0, "March in place, lifting knees comfortably, swinging arms.", "Stop if dizzy."),
            new Exercise(null, "Jumping jacks", "Full Body", FitnessLevel.BEGINNER, ExerciseCategory.WARMUP,
                    8.0, "Jump while spreading legs and raising arms overhead, then return.", "Land softly on the balls of your feet."),
            new Exercise(null, "Squats", "Legs", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    6.0, "Stand with feet shoulder-width apart, lower hips back and down, then rise.", "Keep knees aligned with toes, don't let them cave in."),
            new Exercise(null, "Lunges", "Legs", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    6.0, "Step forward, lower until both knees are at ~90 degrees, push back up.", "Keep front knee behind your toes."),
            new Exercise(null, "Push-ups", "Chest", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    7.0, "Hands under shoulders, lower chest to the floor, push back up.", "Drop to knees if full push-ups are too hard."),
            new Exercise(null, "Wall push-ups", "Chest", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    4.0, "Stand facing a wall, hands on wall, bend elbows to bring chest closer, push back.", "A gentler alternative to floor push-ups."),
            new Exercise(null, "Glute bridges", "Glutes", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    5.0, "Lie on your back, knees bent, lift hips toward the ceiling, lower slowly.", "Squeeze glutes at the top, avoid arching your lower back."),
            new Exercise(null, "Plank", "Core", FitnessLevel.BEGINNER, ExerciseCategory.MAIN,
                    5.0, "Hold a push-up position on forearms, body in a straight line.", "Don't let your hips sag or pike up."),
            new Exercise(null, "Mountain climbers", "Full Body", FitnessLevel.INTERMEDIATE, ExerciseCategory.MAIN,
                    10.0, "In plank position, drive knees toward chest alternately at a quick pace.", "Keep hips low and steady, don't rush at the cost of form."),
            new Exercise(null, "High knees", "Cardio", FitnessLevel.INTERMEDIATE, ExerciseCategory.MAIN,
                    9.0, "Jog in place bringing knees up toward hip height as fast as comfortable.", "Land softly, stop if you feel joint pain."),
            new Exercise(null, "Stretching", "Full Body", FitnessLevel.BEGINNER, ExerciseCategory.COOLDOWN,
                    2.0, "Gently stretch major muscle groups used - hamstrings, quads, shoulders, chest.", "Never stretch to the point of pain.")
        ));

        System.out.println("Seeded " + exerciseRepository.count() + " exercises into the database.");
    }
}
