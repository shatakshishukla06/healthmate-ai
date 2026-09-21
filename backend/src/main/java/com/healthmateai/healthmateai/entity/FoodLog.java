package com.healthmateai.healthmateai.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

// One row = "this user ate this food, this many servings, at this meal, on this date."
// We store the QUANTITY (like 1.5 servings), not the final calories -
// so if the Food's nutrition info is ever corrected, old logs stay mathematically consistent.
@Entity
@Table(name = "food_logs")
@Data
@NoArgsConstructor
public class FoodLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(nullable = false)
    private Double quantity; // e.g. 1.0 = one serving, 0.5 = half serving, 2.0 = double

    @Enumerated(EnumType.STRING)
    private MealType mealType;

    private LocalDate loggedDate;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.loggedDate == null) {
            this.loggedDate = LocalDate.now();
        }
    }
}
