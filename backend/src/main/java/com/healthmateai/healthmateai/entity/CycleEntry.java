package com.healthmateai.healthmateai.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

// One row per user - like UserProfile, this gets UPDATED as the user's cycle info
// changes, rather than logging every single period as a separate history row.
// Kept purely informational: no diagnosis logic, no medical claims.
@Entity
@Table(name = "cycle_entries")
@Data
@NoArgsConstructor
public class CycleEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private LocalDate periodStartDate;
    private Integer averageCycleLength; // in days, typically 21-45

    @Column(columnDefinition = "TEXT")
    private String symptoms; // free text, comma-separated is fine

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
