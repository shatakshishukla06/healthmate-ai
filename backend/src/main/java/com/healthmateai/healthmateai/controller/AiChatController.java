package com.healthmateai.healthmateai.controller;

import com.healthmateai.healthmateai.dto.ChatMessageResponse;
import com.healthmateai.healthmateai.dto.ChatRequest;
import com.healthmateai.healthmateai.dto.ChatResponse;
import com.healthmateai.healthmateai.service.AiChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            Authentication authentication,
            @Valid @RequestBody ChatRequest request) {
        String email = authentication.getName();
        return ResponseEntity.ok(aiChatService.chat(email, request));
    }

    @GetMapping("/chat/history")
    public ResponseEntity<List<ChatMessageResponse>> getHistory(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(aiChatService.getHistory(email));
    }
}
