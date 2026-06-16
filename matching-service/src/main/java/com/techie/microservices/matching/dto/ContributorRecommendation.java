package com.techie.microservices.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContributorRecommendation {
    private String userId;
    private String username;
    private String email;
    private double matchScore;
    private List<String> matchReasons;
    private int reputationScore;
    private String experienceLevel;
    private List<String> matchingSkills;
}
