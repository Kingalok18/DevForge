package com.techie.microservices.project.dto;

import com.techie.microservices.project.model.RoleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleDto {
    private String roleId;
    private String title;
    private String description;
    private List<String> requiredSkills;
    private String experienceLevel;
    private RoleStatus status;
    private String assignedUserId;
}
