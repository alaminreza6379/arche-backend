package com.arche.service;

import com.arche.dto.AutomationDto;
import com.arche.entity.Automation;
import com.arche.entity.User;
import com.arche.repository.AutomationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AutomationService {

    private final AutomationRepository automationRepository;

    public List<AutomationDto> getAutomations(User user) {
        return automationRepository.findByUser(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AutomationDto createAutomation(User user, AutomationDto dto) {
        Automation automation = Automation.builder()
                .user(user)
                .name(dto.getName())
                .enabled(dto.isEnabled())
                .trigger(dto.getTrigger())
                .actions(dto.getActions())
                .build();
        
        return mapToDto(automationRepository.save(automation));
    }

    @Transactional
    public AutomationDto updateAutomation(User user, UUID id, AutomationDto dto) {
        Automation automation = automationRepository.findById(id)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new RuntimeException("Automation not found"));
        
        automation.setName(dto.getName());
        automation.setEnabled(dto.isEnabled());
        automation.setTrigger(dto.getTrigger());
        automation.setActions(dto.getActions());
        
        return mapToDto(automationRepository.save(automation));
    }

    @Transactional
    public void deleteAutomation(User user, UUID id) {
        Automation automation = automationRepository.findById(id)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new RuntimeException("Automation not found"));
        
        automationRepository.delete(automation);
    }

    private AutomationDto mapToDto(Automation automation) {
        return AutomationDto.builder()
                .id(automation.getId())
                .name(automation.getName())
                .enabled(automation.isEnabled())
                .trigger(automation.getTrigger())
                .actions(automation.getActions())
                .createdAt(automation.getCreatedAt())
                .updatedAt(automation.getUpdatedAt())
                .build();
    }
}
