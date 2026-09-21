package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.FoodAiRequest;
import com.healthmateai.healthmateai.dto.FoodAiLogRequest;
import com.healthmateai.healthmateai.dto.FoodLogResponse;
import com.healthmateai.healthmateai.dto.FoodAiResponse;
import com.healthmateai.healthmateai.service.FoodAiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class FoodAiController {

    private final FoodAiService foodAiService;

    @PostMapping("/food-suggestion")
    public ResponseEntity<FoodAiResponse> analyzeFood(
            Authentication authentication,
            @Valid @RequestBody FoodAiRequest request) {
        return ResponseEntity.ok(foodAiService.analyze(authentication.getName(), request));
    }

    @PostMapping("/food-suggestion/log")
    public ResponseEntity<FoodLogResponse> logAnalyzedFood(
            Authentication authentication,
            @Valid @RequestBody FoodAiLogRequest request) {
        return ResponseEntity.ok(foodAiService.logAnalyzedFood(authentication.getName(), request));
    }
}
