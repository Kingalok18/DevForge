package com.techie.microservices.user.service;

import com.techie.microservices.user.dto.UserLinkDto;
import com.techie.microservices.user.dto.UserProfileRequest;
import com.techie.microservices.user.dto.UserProfileResponse;
import com.techie.microservices.user.dto.UserSkillDto;
import com.techie.microservices.user.event.UserProfileEvent;
import com.techie.microservices.user.model.*;
import com.techie.microservices.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final KafkaTemplate<String, UserProfileEvent> kafkaTemplate;

    private static final String USER_PROFILE_TOPIC = "user-profile-events";

    public UserProfileResponse getOrCreateProfile(String userId, String username, String email) {
        User user = userRepository.findById(userId).orElseGet(() -> {
            log.info("User with id {} not found, provisioning default profile", userId);
            User newUser = User.builder()
                    .id(userId)
                    .username(username != null ? username : "dev_" + userId.substring(0, 8))
                    .email(email != null ? email : "dev_" + userId.substring(0, 8) + "@devforge.com")
                    .experienceLevel(ExperienceLevel.JUNIOR)
                    .availabilityHoursPerWeek(10)
                    .reputationScore(0)
                    .bio("Developer on DevForge")
                    .build();
            User saved = userRepository.save(newUser);
            
            // Publish User Created Event
            publishEvent(saved, "USER_CREATED");
            return saved;
        });
        return mapToResponse(user);
    }

    public UserProfileResponse updateProfile(String userId, UserProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found for id: " + userId));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setBio(request.getBio());
        if (request.getExperienceLevel() != null) {
            user.setExperienceLevel(request.getExperienceLevel());
        }
        if (request.getAvailabilityHoursPerWeek() > 0) {
            user.setAvailabilityHoursPerWeek(request.getAvailabilityHoursPerWeek());
        }

        // Update Skills (clear and rebuild for simplicity)
        user.getSkills().clear();
        if (request.getSkills() != null) {
            for (UserSkillDto skillDto : request.getSkills()) {
                user.addSkill(UserSkill.builder()
                        .skillName(skillDto.getSkillName())
                        .proficiency(skillDto.getProficiency())
                        .build());
            }
        }

        // Update Links
        user.getLinks().clear();
        if (request.getLinks() != null) {
            for (UserLinkDto linkDto : request.getLinks()) {
                user.addLink(UserLink.builder()
                        .platform(linkDto.getPlatform())
                        .url(linkDto.getUrl())
                        .build());
            }
        }

        User updatedUser = userRepository.save(user);
        log.info("Profile updated for user id: {}", userId);
        
        // Publish Profile Updated Event
        publishEvent(updatedUser, "PROFILE_UPDATED");

        return mapToResponse(updatedUser);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        return mapToResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> searchBySkill(String skillName) {
        return userRepository.findBySkillName(skillName).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public UserProfileResponse awardReputationPoints(String userId, int points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setReputationScore(user.getReputationScore() + points);
        User updated = userRepository.save(user);
        log.info("Awarded {} reputation points to user {}. New score: {}", points, userId, updated.getReputationScore());
        publishEvent(updated, "REPUTATION_CHANGED");
        return mapToResponse(updated);
    }

    private void publishEvent(User user, String eventType) {
        List<String> skillNames = user.getSkills().stream()
                .map(UserSkill::getSkillName)
                .collect(Collectors.toList());

        UserProfileEvent event = UserProfileEvent.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .experienceLevel(user.getExperienceLevel().name())
                .availability(user.getAvailabilityHoursPerWeek())
                .reputationScore(user.getReputationScore())
                .skills(skillNames)
                .eventType(eventType)
                .build();

        try {
            kafkaTemplate.send(USER_PROFILE_TOPIC, user.getId(), event);
            log.info("Published event {} to topic {} for user {}", eventType, USER_PROFILE_TOPIC, user.getId());
        } catch (Exception e) {
            log.error("Failed to publish Kafka event for user {}: {}", user.getId(), e.getMessage());
        }
    }

    private UserProfileResponse mapToResponse(User user) {
        List<UserSkillDto> skillDtos = user.getSkills().stream()
                .map(s -> new UserSkillDto(s.getSkillName(), s.getProficiency()))
                .collect(Collectors.toList());

        List<UserLinkDto> linkDtos = user.getLinks().stream()
                .map(l -> new UserLinkDto(l.getPlatform(), l.getUrl()))
                .collect(Collectors.toList());

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .bio(user.getBio())
                .experienceLevel(user.getExperienceLevel())
                .availabilityHoursPerWeek(user.getAvailabilityHoursPerWeek())
                .reputationScore(user.getReputationScore())
                .skills(skillDtos)
                .links(linkDtos)
                .build();
    }
}
