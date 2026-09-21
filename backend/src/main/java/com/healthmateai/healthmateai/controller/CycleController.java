package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.CycleRequest;
import com.healthmateai.healthmateai.dto.CycleResponse;
import com.healthmateai.healthmateai.service.CycleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cycle")
@RequiredArgsConstructor
public class CycleController {

    private final CycleService cycleService;

    @PostMapping
    public ResponseEntity<CycleResponse> saveCycle(
            Authentication authentication,
            @Valid @RequestBody CycleRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(cycleService.saveOrUpdate(email, request));
    }

    @GetMapping
    public ResponseEntity<CycleResponse> getCycle(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(cycleService.getCycle(email));
    }
}
