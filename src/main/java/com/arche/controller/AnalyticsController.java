package com.arche.controller;

import com.arche.dto.AnalyticsEventRequest;
import com.arche.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Slf4j
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @PostMapping("/event")
    public ResponseEntity<Void> logEvent(@RequestBody AnalyticsEventRequest request) {
        log.info("Received analytics event: {}", request.getName());
        analyticsService.saveEvent(request.getName(), request.getParams());
        return ResponseEntity.ok().build();
    }
}
