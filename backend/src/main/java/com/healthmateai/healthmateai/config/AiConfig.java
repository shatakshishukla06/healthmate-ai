package com.healthmateai.healthmateai.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class AiConfig {

    // RestTemplate is Spring's built-in tool for calling external APIs (like Gemini).
    @Bean
    public RestTemplate aiRestTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofSeconds(30))
                .build();
    }

    // ObjectMapper is used by AiChatService to parse the AI response.
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}