package com.arche.controller;

import com.arche.common.response.ApiResponse;
import com.arche.dto.DeviceDto;
import com.arche.dto.DeviceRegistrationRequest;
import com.arche.entity.User;
import com.arche.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping("/register")
    public ApiResponse<DeviceDto> registerDevice(@AuthenticationPrincipal User user, 
                                               @Valid @RequestBody DeviceRegistrationRequest request) {
        return ApiResponse.success(deviceService.registerDevice(user, request));
    }

    @GetMapping
    public ApiResponse<List<DeviceDto>> getDevices(@AuthenticationPrincipal User user) {
        return ApiResponse.success(deviceService.getDevices(user));
    }
}
