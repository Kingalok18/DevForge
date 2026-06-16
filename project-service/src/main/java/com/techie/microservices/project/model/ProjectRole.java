package com.techie.microservices.project.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRole {
    private String roleId;
    private String title;
    private String description;
    private List<String> requiredSkills;
    private String experienceLevel; // JUNIOR, MID, SENIOR
    private RoleStatus status;
    private String assignedUserId; // Nullable
}
