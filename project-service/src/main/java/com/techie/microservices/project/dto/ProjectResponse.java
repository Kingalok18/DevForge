package com.techie.microservices.project.dto;

import com.techie.microservices.project.model.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponse {
    private String id;
    private String title;
    private String description;
    private String ownerId;
    private ProjectStatus status;
    private List<ProjectRoleDto> roles;
    private List<ProjectApplicationDto> applications;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
