package com.arche.service;

import com.arche.dto.DeviceDto;
import com.arche.dto.DeviceRegistrationRequest;
import com.arche.entity.Device;
import com.arche.entity.User;
import com.arche.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    @Transactional
    public DeviceDto registerDevice(User user, DeviceRegistrationRequest request) {
        Device device = Device.builder()
                .user(user)
                .deviceName(request.getDeviceName())
                .pushToken(request.getPushToken())
                .build();
        
        device = deviceRepository.save(device);
        
        return mapToDto(device);
    }

    public List<DeviceDto> getDevices(User user) {
        return deviceRepository.findByUser(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private DeviceDto mapToDto(Device device) {
        return DeviceDto.builder()
                .id(device.getId())
                .deviceName(device.getDeviceName())
                .pushToken(device.getPushToken())
                .lastSeenAt(device.getLastSeenAt())
                .build();
    }
}
