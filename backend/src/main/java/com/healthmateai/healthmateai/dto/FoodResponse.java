package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FoodResponse {
    private Long id;
    private String name;
    private String servingDescription;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
    private Double fiber;
}
