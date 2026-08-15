package com.arche.service;

import com.arche.dto.CommandDto;
import com.arche.dto.CommandStatusUpdateRequest;
import com.arche.entity.Command;
import com.arche.entity.User;
import com.arche.repository.CommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommandService {

    private final CommandRepository commandRepository;

    public List<CommandDto> getCommands(User user) {
        return commandRepository.findByUser(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommandDto updateCommandStatus(UUID commandId, CommandStatusUpdateRequest request) {
        Command command = commandRepository.findById(commandId)
                .orElseThrow(() -> new RuntimeException("Command not found"));
        
        command.setStatus(request.getStatus());
        if (request.getResult() != null) {
            command.setResult(request.getResult());
        }
        
        command = commandRepository.save(command);
        return mapToDto(command);
    }

    private CommandDto mapToDto(Command command) {
        return CommandDto.builder()
                .id(command.getId())
                .deviceId(command.getDevice() != null ? command.getDevice().getId() : null)
                .input(command.getInput())
                .status(command.getStatus())
                .executionPlan(command.getExecutionPlan())
                .result(command.getResult())
                .createdAt(command.getCreatedAt())
                .build();
    }
}
