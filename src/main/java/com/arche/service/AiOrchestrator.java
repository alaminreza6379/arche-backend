package com.arche.service;

import com.arche.dto.AiMessageDto;
import com.arche.dto.ChatResponse;
import com.arche.entity.*;
import com.arche.repository.*;
import com.arche.service.ai.AiProvider;
import com.arche.service.ai.AiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiOrchestrator {

    private final AiProvider aiProvider;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final CommandRepository commandRepository;
    private final DeviceRepository deviceRepository;
    private final EntitlementService entitlementService;
    private final AnalyticsService analyticsService;

    @Transactional
    public ChatResponse processMessage(User user, UUID conversationId, String userPrompt) {
        // Feature gating
        if (userPrompt.toLowerCase().contains("advanced") && !entitlementService.hasEntitlement(user, "ADVANCED_AI")) {
            throw new RuntimeException("ADVANCED_AI entitlement required for this request");
        }

        // Usage tracking
        analyticsService.logEvent(user, "AI_CHAT_CALL", "{\"prompt_length\":" + userPrompt.length() + "}");

        Conversation conversation;
        if (conversationId != null) {
            conversation = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
        } else {
            conversation = Conversation.builder()
                    .user(user)
                    .title(userPrompt.substring(0, Math.min(userPrompt.length(), 30)))
                    .build();
            conversation = conversationRepository.save(conversation);
        }

        // Save user message
        Message userMessage = Message.builder()
                .conversation(conversation)
                .role("user")
                .content(userPrompt)
                .build();
        messageRepository.save(userMessage);

        // Get history
        List<Message> history = messageRepository.findByConversationOrderByCreatedAtAsc(conversation);

        // Generate AI response
        AiResponse aiResponse = aiProvider.generate(user, userPrompt, history);

        // Save AI message
        Message assistantMessage = Message.builder()
                .conversation(conversation)
                .role("assistant")
                .content(aiResponse.getContent())
                .build();
        messageRepository.save(assistantMessage);

        UUID commandId = null;
        if (aiResponse.getExecutionPlan() != null) {
            // If there's an execution plan, create a Command for the user's primary device (mocking logic)
            List<Device> devices = deviceRepository.findByUser(user);
            if (!devices.isEmpty()) {
                Command command = Command.builder()
                        .user(user)
                        .device(devices.get(0)) // Use first device for now
                        .input(userPrompt)
                        .status(CommandStatus.RECEIVED)
                        .executionPlan(aiResponse.getExecutionPlan())
                        .build();
                command = commandRepository.save(command);
                commandId = command.getId();
            }
        }

        return ChatResponse.builder()
                .conversationId(conversation.getId())
                .response(AiMessageDto.builder()
                        .role("assistant")
                        .content(aiResponse.getContent())
                        .build())
                .executionPlan(aiResponse.getExecutionPlan())
                .commandId(commandId)
                .build();
    }
}
