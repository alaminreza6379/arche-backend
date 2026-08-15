package com.arche.controller;

import com.arche.common.response.ApiResponse;
import com.arche.dto.CommandDto;
import com.arche.dto.CommandStatusUpdateRequest;
import com.arche.entity.User;
import com.arche.service.CommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/commands")
@RequiredArgsConstructor
public class CommandController {

    private final CommandService commandService;

    @GetMapping
    public ApiResponse<List<CommandDto>> getCommands(@AuthenticationPrincipal User user) {
        return ApiResponse.success(commandService.getCommands(user));
    }

    @PatchMapping("/{commandId}/status")
    public ApiResponse<CommandDto> updateCommandStatus(@PathVariable UUID commandId, 
                                                      @Valid @RequestBody CommandStatusUpdateRequest request) {
        return ApiResponse.success(commandService.updateCommandStatus(commandId, request));
    }

    @PostMapping("/{commandId}/result")
    public ApiResponse<CommandDto> reportCommandResult(@PathVariable UUID commandId,
                                                      @Valid @RequestBody CommandStatusUpdateRequest request) {
        request.setStatus(com.arche.entity.CommandStatus.COMPLETED);
        return ApiResponse.success(commandService.updateCommandStatus(commandId, request));
    }
}
