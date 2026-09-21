package com.healthmateai.healthmateai.exception;

// Thrown for ANY AI-related failure - missing key, provider timeout, bad response, etc.
// We always show a safe, generic message to the user and never leak the real cause.
public class AiServiceException extends RuntimeException {
    public AiServiceException(String message) {
        super(message);
    }
}
