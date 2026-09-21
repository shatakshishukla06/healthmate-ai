package com.healthmateai.healthmateai.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// This is a SEPARATE table from 'users' - linked one-to-one.
// Why separate? Login info (email/password) rarely changes.
// Profile info (weight, goal) changes often. Keeping them apart keeps things clean.
@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @OneToOne = one profile belongs to exactly one user, and vice versa.
    // @JoinColumn creates a "user_id" column in this table pointing back to the users table.
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private Integer age;

    @Enumerated(EnumType.STRING) // store "MALE" as text in DB, not a confusing number
    private Gender gender;

    private Double heightCm;
    private Double weightKg;
    private Double targetWeightKg;

    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;

    @Enumerated(EnumType.STRING)
    private Goal goal;

    @Enumerated(EnumType.STRING)
    private FitnessLevel fitnessLevel;

    private String dietPreference; // e.g. "VEGETARIAN", "NON_VEGETARIAN", "VEGAN"
    private String allergies;      // simple comma-separated text for now, e.g. "peanuts, dairy"

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
