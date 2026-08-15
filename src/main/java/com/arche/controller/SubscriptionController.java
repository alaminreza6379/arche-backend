package com.arche.controller;

import com.arche.dto.RevenueCatEvent;
import com.arche.entity.Subscription;
import com.arche.entity.User;
import com.arche.repository.SubscriptionRepository;
import com.arche.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody RevenueCatEvent event) {
        log.info("Received RevenueCat event: {}", event.getEvent().getType());
        
        String appUserId = event.getEvent().getAppUserId();
        try {
            UUID userId = UUID.fromString(appUserId);
            userRepository.findById(userId).ifPresent(user -> {
                updateSubscription(user, event.getEvent());
            });
        } catch (IllegalArgumentException e) {
            log.error("Invalid user ID in RevenueCat event: {}", appUserId);
        }

        return ResponseEntity.ok().build();
    }

    private void updateSubscription(User user, RevenueCatEvent.EventDetail detail) {
        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElse(Subscription.builder().user(user).build());

        if (detail.getEntitlementIds() != null && !detail.getEntitlementIds().isEmpty()) {
            subscription.setEntitlement(detail.getEntitlementIds().get(0));
        }
        
        subscription.setProductId(detail.getProductId());
        subscription.setStatus("active"); // Simplified for now
        
        if (detail.getExpirationAtMs() != null) {
            subscription.setExpiresAt(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(detail.getExpirationAtMs()), ZoneId.systemDefault()));
        }

        if ("EXPIRATION".equals(detail.getType())) {
            subscription.setStatus("expired");
        } else if ("CANCELLATION".equals(detail.getType())) {
            subscription.setStatus("canceled");
        }

        subscriptionRepository.save(subscription);
    }
}
