package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class CycleResponse {
    private LocalDate periodStartDate;
    private Integer averageCycleLength;
    private String symptoms;
    private String notes;

    // Everything below is a CALCULATED ESTIMATE, clearly labeled as such -
    // never presented as medically precise or guaranteed.
    private String currentPhaseEstimate;
    private LocalDate estimatedNextPeriodDate;
    private Integer daysUntilEstimatedPeriod;
    private String wellnessTip;
}
