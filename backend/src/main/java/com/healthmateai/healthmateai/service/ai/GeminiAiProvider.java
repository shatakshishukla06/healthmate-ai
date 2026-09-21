package com.healthmateai.healthmateai.service.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.healthmateai.healthmateai.exception.AiServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

// This is the ONLY class that knows Google's Gemini API exists.
// Everything else in the app (AiChatService, AiContextBuilderService) only ever
// talks to the generic AiProvider interface - swapping providers again later
// only ever means writing one more class like this one.
@Component
@Slf4j
public class GeminiAiProvider implements AiProvider {

    private final RestTemplate restTemplate;

    @Value("${ai.api.key:}")
    private String apiKey;

    @Value("${ai.api.base-url}")
    private String baseUrl;

    @Value("${ai.model}")
    private String model;

    private static final int MAX_OUTPUT_TOKENS = 800;

    public GeminiAiProvider(RestTemplate aiRestTemplate) {
        this.restTemplate = aiRestTemplate;
    }

    @Override
    public String generateReply(String systemPrompt, String userMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiServiceException(
                    "AI service is not configured. Please set the AI_API_KEY environment variable.");
        }

        String url = baseUrl + "/" + model + ":generateContent";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);

        GeminiRequest requestBody = new GeminiRequest(
                new GeminiInstruction(List.of(new GeminiPart(systemPrompt))),
                List.of(new GeminiContent(List.of(new GeminiPart(userMessage)))),
                new GeminiGenerationConfig(MAX_OUTPUT_TOKENS)
        );

        HttpEntity<GeminiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            GeminiResponse response = restTemplate.postForObject(url, entity, GeminiResponse.class);

            if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
                throw new AiServiceException("The AI assistant did not return a response. Please try again.");
            }

            GeminiContent content = response.candidates().get(0).content();
            if (content == null || content.parts() == null || content.parts().isEmpty()) {
                throw new AiServiceException("The AI assistant returned an empty response. Please try again.");
            }

            return content.parts().get(0).text().trim();

        } catch (RestClientException ex) {
            // Real error goes to our own logs only - the user never sees raw provider details.
            log.error("Gemini API call failed: {}", ex.getMessage());
            throw new AiServiceException("The AI assistant is temporarily unavailable. Please try again in a moment.");
        }
    }

    // ---- Minimal shapes matching Gemini's exact JSON format - not your app's real DTOs ----

    private record GeminiPart(String text) {}

    private record GeminiContent(List<GeminiPart> parts) {}

    private record GeminiInstruction(List<GeminiPart> parts) {}

    private record GeminiGenerationConfig(int maxOutputTokens) {}

    private record GeminiRequest(
            @com.fasterxml.jackson.annotation.JsonProperty("system_instruction") GeminiInstruction systemInstruction,
            List<GeminiContent> contents,
            @com.fasterxml.jackson.annotation.JsonProperty("generationConfig") GeminiGenerationConfig generationConfig
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiCandidate(GeminiContent content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiResponse(List<GeminiCandidate> candidates) {}
}
