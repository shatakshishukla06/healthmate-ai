package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.DietPlanResponse;
import com.healthmateai.healthmateai.service.DietPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/diet-plan")
@RequiredArgsConstructor
public class DietPlanController {

    private final DietPlanService dietPlanService;

    @PostMapping("/generate")
    public ResponseEntity<DietPlanResponse> generatePlan(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(dietPlanService.generatePlan(email));
    }

    @GetMapping
    public ResponseEntity<DietPlanResponse> getCurrentPlan(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(dietPlanService.getCurrentPlan(email));
    }
}
