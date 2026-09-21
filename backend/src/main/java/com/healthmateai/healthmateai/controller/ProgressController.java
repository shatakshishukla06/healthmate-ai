package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.*;
import com.healthmateai.healthmateai.service.ProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    // Authentication.getName() is the SAME trick used in every controller since Phase 2 -
    // it comes from the JWT token, so a user can only ever add/see THEIR OWN data.
    @PostMapping("/weight")
    public ResponseEntity<WeightEntryResponse> addWeight(
            Authentication authentication,
            @Valid @RequestBody WeightEntryRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(progressService.addWeightEntry(email, request));
    }

    @GetMapping("/weight")
    public ResponseEntity<List<WeightEntryResponse>> getWeightHistory(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(progressService.getWeightHistory(email));
    }

    @GetMapping("/summary")
    public ResponseEntity<ProgressSummaryResponse> getSummary(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(progressService.getProgressSummary(email));
    }

    @GetMapping("/chart")
    public ResponseEntity<ProgressChartResponse> getChartData(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(progressService.getChartData(email));
    }
}
