package com.arche.dto;

import com.arche.entity.CommandStatus;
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
public class CommandDto {
    private UUID id;
    private UUID deviceId;
    private String input;
    private CommandStatus status;
    private String executionPlan;
    private String result;
    private LocalDateTime createdAt;
}
