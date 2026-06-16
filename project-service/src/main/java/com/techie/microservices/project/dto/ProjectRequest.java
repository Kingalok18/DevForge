package com.techie.microservices.project.dto;

import com.techie.microservices.project.model.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequest {
    private String title;
    private String description;
    private ProjectStatus status;
    private List<ProjectRoleDto> roles;
}
