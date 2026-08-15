package com.arche.controller;

import com.arche.common.response.ApiResponse;
import com.arche.dto.AutomationDto;
import com.arche.entity.User;
import com.arche.service.AutomationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/automations")
@RequiredArgsConstructor
public class AutomationController {

    private final AutomationService automationService;

    @GetMapping
    public ApiResponse<List<AutomationDto>> getAutomations(@AuthenticationPrincipal User user) {
        return ApiResponse.success(automationService.getAutomations(user));
    }

    @PostMapping
    public ApiResponse<AutomationDto> createAutomation(@AuthenticationPrincipal User user,
                                                     @Valid @RequestBody AutomationDto dto) {
        return ApiResponse.success(automationService.createAutomation(user, dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<AutomationDto> updateAutomation(@AuthenticationPrincipal User user,
                                                     @PathVariable UUID id,
                                                     @Valid @RequestBody AutomationDto dto) {
        return ApiResponse.success(automationService.updateAutomation(user, id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAutomation(@AuthenticationPrincipal User user,
                                            @PathVariable UUID id) {
        automationService.deleteAutomation(user, id);
        return ApiResponse.success(null);
    }
}
