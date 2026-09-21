package com.healthmateai.healthmateai.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.time.LocalDate;

@Data
public class WeightEntryRequest {

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be a positive number")
    private Double weightKg;

    // Optional - if not given, we use today's date. Send it to backfill a past date.
    private LocalDate recordedDate;
}
