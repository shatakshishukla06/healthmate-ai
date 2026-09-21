package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.DailySummaryResponse;
import com.healthmateai.healthmateai.dto.FoodLogRequest;
import com.healthmateai.healthmateai.dto.FoodLogResponse;
import com.healthmateai.healthmateai.service.FoodLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/food-log")
@RequiredArgsConstructor
public class FoodLogController {

    private final FoodLogService foodLogService;

    @PostMapping
    public ResponseEntity<FoodLogResponse> logFood(
            Authentication authentication,
            @Valid @RequestBody FoodLogRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(foodLogService.logFood(email, request));
    }

    @GetMapping("/today")
    public ResponseEntity<DailySummaryResponse> getTodaySummary(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(foodLogService.getTodaySummary(email));
    }

    // Optional: check any past day, e.g. GET /api/food-log?date=2026-09-15
    @GetMapping
    public ResponseEntity<DailySummaryResponse> getSummaryByDate(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        String email = authentication.getName();
        return ResponseEntity.ok(foodLogService.getSummaryForDate(email, date));
    }
}
