package com.techie.microservices.user.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileEvent {
    private String userId;
    private String username;
    private String email;
    private String experienceLevel;
    private int availability;
    private int reputationScore;
    private List<String> skills;
    private String eventType; // USER_CREATED, PROFILE_UPDATED
}
