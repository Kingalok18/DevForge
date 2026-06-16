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
public class ProjectRecommendation {
    private String projectId;
    private String projectTitle;
    private String roleId;
    private String roleTitle;
    private double matchScore;
    private List<String> matchReasons;
    private List<String> matchingSkills;
    private List<String> missingSkills;
}
