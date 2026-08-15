package com.arche.service.ai;

import com.arche.dto.GeminiRequest;
import com.arche.dto.GeminiResponse;
import com.arche.entity.Message;
import com.arche.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GeminiAiProvider implements AiProvider {

    private final WebClient webClient;
    
    @Value("${arche.ai.gemini-api-key:}")
    private String apiKey;

    public GeminiAiProvider(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://generativelanguage.googleapis.com/v1beta").build();
    }

    @Override
    public AiResponse generate(User user, String prompt, List<Message> history) {
        if (apiKey == null || apiKey.isEmpty()) {
            return generateMockResponse(user, prompt);
        }

        String salutation = user.getSalutation() != null ? user.getSalutation() : "Sir";
        String systemPrompt = String.format(
            "You are ARCHE, a high-functioning neural assistant inspired by JARVIS. " +
            "You are loyal, efficient, and professional. Address the user as %s. " +
            "When a user wants to build a website, follow this protocol:\n" +
            "1. Acknowledge with 'Okay %s' and ask what type of website they want.\n" +
            "2. Once they specify the type, provide a high-level task plan and ask if they prefer the 'Free' or 'Paid' tier.\n" +
            "3. If 'Free', generate the core HTML/CSS/JS code blocks.\n" +
            "4. If 'Paid', explain the pro features and proceed with an advanced configuration plan.\n\n" +
            "For actionable requests, you must provide a structured JSON execution plan in your response. " +
            "Format: [PLAN]{\"tool\": \"TOOL_NAME\", \"parameters\": {...}}[PLAN]. " +
            "Available tools: OPEN_APP, SEARCH_WEB, HOME_AUTOMATION, WEBSITE_BUILDER.", 
            salutation, salutation
        );

        List<GeminiRequest.Content> contents = history.stream()
                .map(m -> GeminiRequest.Content.builder()
                        .role(m.getRole().equals("user") ? "user" : "model")
                        .parts(List.of(GeminiRequest.Part.builder().text(m.getContent()).build()))
                        .build())
                .collect(Collectors.toCollection(ArrayList::new));

        // Add current prompt if not in history yet (Orchestrator usually saves it before calling generate)
        // But for safety:
        if (contents.isEmpty() || !contents.get(contents.size() - 1).getParts().get(0).getText().equals(prompt)) {
            contents.add(GeminiRequest.Content.builder()
                    .role("user")
                    .parts(List.of(GeminiRequest.Part.builder().text(prompt).build()))
                    .build());
        }

        GeminiRequest request = GeminiRequest.builder()
                .contents(contents)
                .systemInstruction(GeminiRequest.SystemInstruction.builder()
                        .parts(List.of(GeminiRequest.Part.builder().text(systemPrompt).build()))
                        .build())
                .build();

        try {
            GeminiResponse response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.path("/models/gemini-1.5-flash:generateContent")
                            .queryParam("key", apiKey)
                            .build())
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(GeminiResponse.class)
                    .block();

            if (response != null && !response.getCandidates().isEmpty()) {
                String text = response.getCandidates().get(0).getContent().getParts().get(0).getText();
                return parseResponse(text);
            }
        } catch (Exception e) {
            log.error("Error calling Gemini API", e);
        }

        return generateMockResponse(user, prompt);
    }

    private AiResponse parseResponse(String text) {
        String executionPlan = null;
        String content = text;

        if (text.contains("[PLAN]")) {
            int start = text.indexOf("[PLAN]") + 6;
            int end = text.lastIndexOf("[PLAN]");
            if (end > start) {
                executionPlan = text.substring(start, end).trim();
                content = text.replace("[PLAN]" + executionPlan + "[PLAN]", "").trim();
            }
        }

        return AiResponse.builder()
                .content(content)
                .executionPlan(executionPlan)
                .build();
    }

    private AiResponse generateMockResponse(User user, String prompt) {
        String salutation = user.getSalutation() != null ? user.getSalutation() : "Sir";
        String lowerPrompt = prompt.toLowerCase();
        String executionPlan = null;
        String content;

        if (lowerPrompt.contains("open") || lowerPrompt.contains("launch")) {
            String appName = prompt.replaceFirst("(?i)open|launch", "").trim();
            content = String.format("Of course, %s. Opening %s for you.", salutation, appName);
            executionPlan = String.format("{\"tool\": \"OPEN_APP\", \"parameters\": {\"packageName\": \"%s\"}}", appName.toLowerCase());
        } else if (lowerPrompt.contains("website")) {
            content = String.format("Certainly, %s. What type of website would you like me to build?", salutation);
            executionPlan = "{\"tool\": \"WEBSITE_BUILDER\", \"parameters\": {\"step\": \"IDENTIFY_TYPE\"}}";
        } else {
            content = String.format("I am at your service, %s. How can I assist you further?", salutation);
        }

        return AiResponse.builder()
                .content(content)
                .executionPlan(executionPlan)
                .build();
    }
}
