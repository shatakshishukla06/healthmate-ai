package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.WorkoutPlanResponse;
import com.healthmateai.healthmateai.service.WorkoutPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workout-plan")
@RequiredArgsConstructor
public class WorkoutPlanController {

    private final WorkoutPlanService workoutPlanService;

    @PostMapping("/generate")
    public ResponseEntity<WorkoutPlanResponse> generatePlan(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(workoutPlanService.generatePlan(email));
    }

    @GetMapping
    public ResponseEntity<WorkoutPlanResponse> getCurrentPlan(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(workoutPlanService.getCurrentPlan(email));
    }
}
