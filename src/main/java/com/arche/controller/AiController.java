package com.arche.controller;

import com.arche.common.response.ApiResponse;
import com.arche.dto.ChatRequest;
import com.arche.dto.ChatResponse;
import com.arche.entity.User;
import com.arche.service.AiOrchestrator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiOrchestrator aiOrchestrator;

    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(@AuthenticationPrincipal User user, 
                                        @Valid @RequestBody ChatRequest request) {
        return ApiResponse.success(aiOrchestrator.processMessage(user, request.getConversationId(), request.getMessage()));
    }
}
