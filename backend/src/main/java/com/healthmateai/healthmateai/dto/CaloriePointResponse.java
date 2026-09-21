package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class CaloriePointResponse {
    private LocalDate date;
    private Double totalCalories;
}
