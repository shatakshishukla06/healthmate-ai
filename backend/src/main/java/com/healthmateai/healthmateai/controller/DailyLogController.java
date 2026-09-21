package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.DailyLogResponse;
import com.healthmateai.healthmateai.dto.StepsLogRequest;
import com.healthmateai.healthmateai.dto.WaterLogRequest;
import com.healthmateai.healthmateai.service.DailyLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/daily-log")
@RequiredArgsConstructor
public class DailyLogController {

    private final DailyLogService dailyLogService;

    @GetMapping("/today")
    public ResponseEntity<DailyLogResponse> getToday(Authentication authentication) {
        return ResponseEntity.ok(dailyLogService.getToday(authentication.getName()));
    }

    @PostMapping("/water")
    public ResponseEntity<DailyLogResponse> addWater(
            Authentication authentication, @Valid @RequestBody WaterLogRequest request) {
        return ResponseEntity.ok(dailyLogService.addWater(authentication.getName(), request.getAmountMl()));
    }

    @PostMapping("/steps")
    public ResponseEntity<DailyLogResponse> setSteps(
            Authentication authentication, @Valid @RequestBody StepsLogRequest request) {
        return ResponseEntity.ok(dailyLogService.setSteps(authentication.getName(), request.getSteps()));
    }
}
