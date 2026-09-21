package com.healthmateai.healthmateai.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "exercises")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String muscleGroup; // e.g. "Legs", "Core", "Cardio"

    // Reusing the SAME FitnessLevel enum from Phase 2's UserProfile -
    // no need to invent a new one just for exercises.
    @Enumerated(EnumType.STRING)
    private FitnessLevel difficulty;

    @Enumerated(EnumType.STRING)
    private ExerciseCategory category;

    private Double caloriesPerMinute;
    private String instructions;
    private String safetyNotes;
}
