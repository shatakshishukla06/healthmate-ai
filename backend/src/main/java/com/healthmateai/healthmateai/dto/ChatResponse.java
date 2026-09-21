package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class ChatResponse {
    private String message;
    private LocalDateTime timestamp;
    private boolean contextUsed; // true if we found real profile/food/plan data to personalize with

    // NEW for Phase 9 - wellness risk flagging. All four are null/empty for ordinary
    // questions (diet, workout, general chat) - the frontend only shows a risk card
    // when riskLevel is present. NEVER a diagnosis - just a screening-style pointer.
    private String riskLevel;              // "GREEN", "YELLOW", "RED", or null
    private String riskTitle;              // short human label, e.g. "Consider a check-up"
    private List<String> possibleConsiderations; // general possibilities, never stated as fact
    private List<String> recommendations;        // safe, general next steps
}
