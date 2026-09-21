package com.healthmateai.healthmateai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StepsLogRequest {
    @NotNull(message = "Steps is required")
    @Min(value = 0, message = "Steps cannot be negative")
    @Max(value = 100000, message = "That doesn't look like a realistic daily step count")
    private Integer steps;
}
