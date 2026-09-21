package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.ProfileRequest;
import com.healthmateai.healthmateai.dto.ProfileResponse;
import com.healthmateai.healthmateai.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Remember JwtAuthFilter from Phase 1? It already figured out WHO is making
    // this request and stored it. "Authentication" here just lets us grab that email -
    // we never need the user to tell us their own ID, we already know from their token.
    @GetMapping
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(profileService.getProfile(email));
    }

    @PutMapping
    public ResponseEntity<ProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(profileService.saveOrUpdateProfile(email, request));
    }
}
