package com.arche.service;

import com.arche.entity.Subscription;
import com.arche.entity.User;
import com.arche.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EntitlementService {

    private final SubscriptionRepository subscriptionRepository;

    public boolean hasEntitlement(User user, String entitlement) {
        return subscriptionRepository.findByUser(user)
                .map(sub -> sub.getEntitlement().equals(entitlement) && 
                            (sub.getExpiresAt() == null || sub.getExpiresAt().isAfter(LocalDateTime.now())) &&
                            "active".equalsIgnoreCase(sub.getStatus()))
                .orElse(false);
    }
}
