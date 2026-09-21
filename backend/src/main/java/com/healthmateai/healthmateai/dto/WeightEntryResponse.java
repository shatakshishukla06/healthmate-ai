package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class WeightEntryResponse {
    private Long id;
    private Double weightKg;
    private LocalDate recordedDate;
}
