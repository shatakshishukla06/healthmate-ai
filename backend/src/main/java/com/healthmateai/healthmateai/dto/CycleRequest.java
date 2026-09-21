package com.healthmateai.healthmateai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CycleRequest {

    @NotNull(message = "Last period start date is required")
    private LocalDate periodStartDate;

    @NotNull(message = "Average cycle length is required")
    @Min(value = 15, message = "Cycle length must be at least 15 days")
    @Max(value = 60, message = "Cycle length must be 60 days or fewer")
    private Integer averageCycleLength;

    private String symptoms; // optional, free text
    private String notes;    // optional, free text
}
