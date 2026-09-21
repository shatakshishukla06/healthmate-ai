package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class DailyLogResponse {
    private LocalDate date;
    private Integer waterMl;
    private Integer waterTargetMl;
    private Integer steps;
    private Integer stepsTarget;
}
