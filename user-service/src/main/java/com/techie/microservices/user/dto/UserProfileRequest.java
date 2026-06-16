package com.techie.microservices.user.dto;

import com.techie.microservices.user.model.ExperienceLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileRequest {
    private String firstName;
    private String lastName;
    private String bio;
    private ExperienceLevel experienceLevel;
    private int availabilityHoursPerWeek;
    private List<UserSkillDto> skills;
    private List<UserLinkDto> links;
}
