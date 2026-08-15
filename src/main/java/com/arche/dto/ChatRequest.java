package com.arche.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class ChatRequest {
    private UUID conversationId;
    @NotBlank
    private String message;
}
