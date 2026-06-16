package com.techie.microservices.user.service;

import com.techie.microservices.user.event.ReputationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReputationConsumer {

    private final UserService userService;

    @KafkaListener(topics = "reputation-events", groupId = "user-service-group")
    public void consumeReputationEvent(ReputationEvent event) {
        log.info("Received ReputationEvent: user={}, points={}, reason='{}'", 
                event.getUserId(), event.getPoints(), event.getReason());
        
        try {
            userService.awardReputationPoints(event.getUserId(), event.getPoints());
        } catch (Exception e) {
            log.error("Failed to update reputation score for user {}: {}", event.getUserId(), e.getMessage());
        }
    }
}
