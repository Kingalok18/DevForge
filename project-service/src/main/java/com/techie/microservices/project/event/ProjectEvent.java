package com.techie.microservices.project.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectEvent {
    private String projectId;
    private String title;
    private String ownerId;
    private String status;
    private List<String> requiredSkills;
    private List<ProjectRoleEventDto> roles;
    private String eventType; // PROJECT_CREATED, PROJECT_UPDATED, PROJECT_STATUS_CHANGED

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProjectRoleEventDto {
        private String roleId;
        private String title;
        private List<String> requiredSkills;
        private String experienceLevel;
        private String status; // OPEN, FILLED
        private String assignedUserId;
    }
}
