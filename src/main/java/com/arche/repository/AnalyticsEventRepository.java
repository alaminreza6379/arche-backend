package com.arche.repository;

import com.arche.entity.AnalyticsEvent;
import com.arche.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, UUID> {
    long countByUserAndEventTypeAndTimestampAfter(User user, String eventType, LocalDateTime timestamp);
}
