package com.healthmateai.healthmateai.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthmateai.healthmateai.dto.ChatMessageResponse;
import com.healthmateai.healthmateai.dto.ChatRequest;
import com.healthmateai.healthmateai.dto.ChatResponse;
import com.healthmateai.healthmateai.entity.*;
import com.healthmateai.healthmateai.repository.AiConversationRepository;
import com.healthmateai.healthmateai.repository.AiMessageRepository;
import com.healthmateai.healthmateai.repository.UserRepository;
import com.healthmateai.healthmateai.service.ai.AiProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiChatService {

    private final AiProvider aiProvider;
    private final AiContextBuilderService contextBuilderService;
    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper; // Spring already provides this bean - no new config needed

    // The delimiter the AI is told to use to separate its human-readable answer
    // from the machine-readable risk data. Never shown to the user - we strip it out.
    private static final String RISK_DELIMITER = "RISK_JSON:";

    // This is FIXED and never changes based on user input - the user cannot override
    // or see this. It's what actually enforces the safety rules from your spec.
    // EXTENDED for Phase 9 with wellness risk-flagging instructions at the end.
    private static final String SYSTEM_PROMPT = """
            You are the HealthMate AI wellness assistant, built into a nutrition and fitness app.
            Be helpful, warm, and concise - a few sentences unless the user clearly wants detail.
            Use the user context provided below when it's relevant to their question, to personalize your answer.
            Always respect their stated diet preference and allergies - never suggest a food that conflicts
            with either of those.
            Avoid recommending extreme, unsafe, or very low-calorie diets, or excessive/unsafe exercise.
            You are NOT a doctor. You must NEVER diagnose any medical condition, including but not limited to
            PCOS, PCOD, diabetes, thyroid disease, or cancer - even if the user asks directly or insists.
            If asked about symptoms or "do I have X", explain that symptoms can have multiple possible causes,
            clearly state that you cannot diagnose, and recommend they discuss it with a qualified healthcare
            professional - especially for anything persistent, severe, or concerning.
            For pregnancy, medication, eating disorder, or emergency-symptom questions, prioritize safety and
            recommend professional medical care.
            Clearly distinguish general wellness information from medical advice, and never invent medical facts.

            WELLNESS RISK FLAGGING (Phase 9):
            After writing your natural-language answer, on its own new line, output a line starting with
            exactly "RISK_JSON:" followed by ONE compact single-line JSON object with these exact keys:
            riskLevel, riskTitle, possibleConsiderations, recommendations.

            - riskLevel must be one of: "NONE", "GREEN", "YELLOW", "RED".
              Use "NONE" (with riskTitle null and both arrays empty) for anything that is not about
              symptoms or a health concern - diet questions, workout questions, general chat, progress questions.
              Use "GREEN" for general wellness questions with no concerning symptoms described.
              Use "YELLOW" when the user describes symptoms that are worth mentioning to a professional but
              are not urgent (e.g. persistent fatigue, irregular periods, mild digestive issues, mild dizziness).
              Use "RED" only when the described symptoms could be urgent or serious and warrant prompt medical
              attention (e.g. severe pain, sudden severe symptoms, signs of a medical emergency).
            - riskTitle: a short 3-6 word label, e.g. "Consider a check-up" or "Seek prompt care". Null if NONE.
            - possibleConsiderations: an array of up to 3 short general possibilities in plain wellness language.
              NEVER phrase these as a diagnosis or as fact - use words like "can be associated with" or "possible".
              Empty array if NONE.
            - recommendations: an array of up to 3 short, safe, general next steps (e.g. "track your symptoms",
              "stay hydrated", "discuss this with a doctor if it continues"). Never a specific medication,
              dosage, or medical treatment. Empty array if NONE.

            Example line (only when relevant):
            RISK_JSON: {"riskLevel":"YELLOW","riskTitle":"Consider a check-up","possibleConsiderations":["Blood sugar changes","Dehydration","Sleep disruption"],"recommendations":["Track symptoms for a few days","Stay well hydrated","See a doctor if it persists or worsens"]}

            Example line for an ordinary question:
            RISK_JSON: {"riskLevel":"NONE","riskTitle":null,"possibleConsiderations":[],"recommendations":[]}
            """;

    public ChatResponse chat(String userEmail, ChatRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        AiContextBuilderService.ContextResult context = contextBuilderService.buildContext(userEmail);

        String fullSystemPrompt = SYSTEM_PROMPT + "\n\nUser context:\n" +
                (context.contextUsed() ? context.text() : "No profile or activity data available yet for this user.");

        String rawReply = aiProvider.generateReply(fullSystemPrompt, request.getMessage());

        // Split the human-readable answer from the trailing risk JSON, and parse it.
        // If ANYTHING goes wrong here, we fall back to showing the raw reply with no
        // risk card at all - the chat feature itself must never break because of this.
        ParsedReply parsed = parseRiskFromReply(rawReply);

        AiConversation conversation = conversationRepository.findByUser(user)
                .orElseGet(() -> {
                    AiConversation newConversation = new AiConversation();
                    newConversation.setUser(user);
                    return conversationRepository.save(newConversation);
                });

        // We persist only the clean, human-readable message in chat history -
        // the internal risk-classification tag is never stored or shown.
        saveMessage(conversation, MessageRole.USER, request.getMessage());
        saveMessage(conversation, MessageRole.ASSISTANT, parsed.message);

        return new ChatResponse(
                parsed.message, LocalDateTime.now(), context.contextUsed(),
                parsed.riskLevel, parsed.riskTitle, parsed.possibleConsiderations, parsed.recommendations
        );
    }

    public List<ChatMessageResponse> getHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return conversationRepository.findByUser(user)
                .map(conversation -> messageRepository.findByConversationOrderByCreatedAtAsc(conversation).stream()
                        .map(m -> new ChatMessageResponse(m.getRole(), m.getContent(), m.getCreatedAt()))
                        .toList())
                .orElse(List.of());
    }

    private void saveMessage(AiConversation conversation, MessageRole role, String content) {
        AiMessage message = new AiMessage();
        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);
        messageRepository.save(message);
    }

    private ParsedReply parseRiskFromReply(String rawReply) {
        if (rawReply == null) {
            return new ParsedReply("", null, null, List.of(), List.of());
        }

        int delimiterIndex = rawReply.indexOf(RISK_DELIMITER);
        if (delimiterIndex < 0) {
            // The model didn't include a risk line at all - perfectly safe fallback,
            // just show the whole reply with no risk card.
            return new ParsedReply(rawReply.trim(), null, null, List.of(), List.of());
        }

        String cleanMessage = rawReply.substring(0, delimiterIndex).trim();
        String jsonPart = rawReply.substring(delimiterIndex + RISK_DELIMITER.length()).trim();

        try {
            RiskData risk = objectMapper.readValue(jsonPart, RiskData.class);
            if (risk.riskLevel() == null || "NONE".equalsIgnoreCase(risk.riskLevel())) {
                return new ParsedReply(cleanMessage, null, null, List.of(), List.of());
            }
            return new ParsedReply(
                    cleanMessage,
                    risk.riskLevel().toUpperCase(),
                    risk.riskTitle(),
                    risk.possibleConsiderations() != null ? risk.possibleConsiderations() : List.of(),
                    risk.recommendations() != null ? risk.recommendations() : List.of()
            );
        } catch (Exception ex) {
            // Safe fallback required by spec: if we can't parse it, show the FULL raw
            // reply (so nothing the AI said is lost) and skip the risk card entirely.
            log.warn("Could not parse RISK_JSON from AI reply: {}", ex.getMessage());
            return new ParsedReply(rawReply.trim(), null, null, List.of(), List.of());
        }
    }

    private record ParsedReply(String message, String riskLevel, String riskTitle,
                                List<String> possibleConsiderations, List<String> recommendations) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RiskData(String riskLevel, String riskTitle,
                             List<String> possibleConsiderations, List<String> recommendations) {}
}
