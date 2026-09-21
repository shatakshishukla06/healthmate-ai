package com.healthmateai.healthmateai.service.ai;

// This is the ABSTRACTION your original spec asked for.
// AiChatService only ever talks to THIS interface - never to Anthropic/OpenAI/Gemini directly.
// To switch providers later, you write ONE new class implementing this interface -
// nothing else in the whole project needs to change.
public interface AiProvider {
    String generateReply(String systemPrompt, String userMessage);
}
