package com.healthmateai.healthmateai.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

// One row = "on this date, this user weighed this much." A diary, separate from
// UserProfile's weightKg (which is just their CURRENT weight for calorie calculations).
@Entity
@Table(name = "weight_entries")
@Data
@NoArgsConstructor
public class WeightEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Double weightKg;
    private LocalDate recordedDate;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
