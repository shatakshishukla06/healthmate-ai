package com.healthmateai.healthmateai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FoodAiRequest {
    @NotBlank(message = "Food or ingredients are required")
    private String input;
}
