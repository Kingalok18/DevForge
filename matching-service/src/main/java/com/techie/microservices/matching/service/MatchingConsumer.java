package com.techie.microservices.matching.service;

import com.techie.microservices.matching.event.ProjectEvent;
import com.techie.microservices.matching.event.UserProfileEvent;
import com.techie.microservices.matching.model.MatchingProject;
import com.techie.microservices.matching.model.MatchingRole;
import com.techie.microservices.matching.model.MatchingUser;
import com.techie.microservices.matching.repository.MatchingProjectRepository;
import com.techie.microservices.matching.repository.MatchingUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingConsumer {

    private final MatchingUserRepository userRepository;
    private final MatchingProjectRepository projectRepository;

    @KafkaListener(topics = "user-profile-events", groupId = "matching-service-group")
    public void consumeUserEvent(UserProfileEvent event) {
        log.info("Received UserProfileEvent type {} for user {}", event.getEventType(), event.getUserId());
        
        if ("USER_CREATED".equals(event.getEventType()) || "PROFILE_UPDATED".equals(event.getEventType()) || "REPUTATION_CHANGED".equals(event.getEventType())) {
            MatchingUser user = MatchingUser.builder()
                    .id(event.getUserId())
                    .username(event.getUsername())
                    .email(event.getEmail())
                    .experienceLevel(event.getExperienceLevel())
                    .availability(event.getAvailability())
                    .reputationScore(event.getReputationScore())
                    .skills(event.getSkills())
                    .build();
            userRepository.save(user);
            log.info("Saved local MatchingUser copy for user {}", event.getUserId());
        }
    }

    @KafkaListener(topics = "project-events", groupId = "matching-service-group")
    public void consumeProjectEvent(ProjectEvent event) {
        log.info("Received ProjectEvent type {} for project {}", event.getEventType(), event.getProjectId());
        
        if ("PROJECT_CREATED".equals(event.getEventType()) || "PROJECT_UPDATED".equals(event.getEventType())) {
            MatchingProject project = MatchingProject.builder()
                    .id(event.getProjectId())
                    .title(event.getTitle())
                    .ownerId(event.getOwnerId())
                    .status(event.getStatus())
                    .requiredSkills(event.getRequiredSkills())
                    .roles(event.getRoles().stream()
                            .map(r -> MatchingRole.builder()
                                    .roleId(r.getRoleId())
                                    .title(r.getTitle())
                                    .requiredSkills(r.getRequiredSkills())
                                    .experienceLevel(r.getExperienceLevel())
                                    .status(r.getStatus())
                                    .assignedUserId(r.getAssignedUserId())
                                    .build())
                            .collect(Collectors.toList()))
                    .build();
            projectRepository.save(project);
            log.info("Saved local MatchingProject copy for project {}", event.getProjectId());
        } else if ("PROJECT_STATUS_CHANGED".equals(event.getEventType())) {
            projectRepository.findById(event.getProjectId()).ifPresent(p -> {
                p.setStatus(event.getStatus());
                projectRepository.save(p);
                log.info("Updated status to {} for local MatchingProject copy", event.getStatus());
            });
        }
    }
}
