package com.healthmateai.healthmateai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class WaterLogRequest {
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be a positive number")
    @Max(value = 5000, message = "That's more than 5 liters in one entry - please log in smaller amounts")
    private Integer amountMl;
}
