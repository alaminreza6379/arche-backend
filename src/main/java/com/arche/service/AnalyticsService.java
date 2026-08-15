package com.arche.service;

import com.arche.entity.AnalyticsEvent;
import com.arche.entity.User;
import com.arche.repository.AnalyticsEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final AnalyticsEventRepository analyticsEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void logEvent(User user, String eventType, String metadata) {
        AnalyticsEvent event = AnalyticsEvent.builder()
                .user(user)
                .eventType(eventType)
                .metadata(metadata)
                .build();
        analyticsEventRepository.save(event);
    }

    @Transactional
    public void saveEvent(String name, Map<String, Object> params) {
        String metadata;
        try {
            metadata = objectMapper.writeValueAsString(params);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize analytics params", e);
            metadata = "{}";
        }

        AnalyticsEvent event = AnalyticsEvent.builder()
                .eventType(name)
                .metadata(metadata)
                .build();
        analyticsEventRepository.save(event);
    }

    public long getAiCallCountToday(User user) {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        return analyticsEventRepository.countByUserAndEventTypeAndTimestampAfter(user, "AI_CHAT_CALL", startOfDay);
    }
}
