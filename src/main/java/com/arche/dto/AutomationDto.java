package com.arche.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationDto {
    private UUID id;
    private String name;
    private boolean enabled;
    private String trigger;
    private String actions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
