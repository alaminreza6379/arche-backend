package com.arche.dto;

import com.arche.entity.CommandStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommandStatusUpdateRequest {
    @NotNull
    private CommandStatus status;
    private String result;
}
