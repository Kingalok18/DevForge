package com.techie.microservices.matching.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchingRole {
    private String roleId;
    private String title;
    private List<String> requiredSkills;
    private String experienceLevel;
    private String status; // OPEN, FILLED
    private String assignedUserId;
}
