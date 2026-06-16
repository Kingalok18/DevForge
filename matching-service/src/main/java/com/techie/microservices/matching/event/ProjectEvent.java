package com.techie.microservices.matching.event;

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
    private String eventType;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProjectRoleEventDto {
        private String roleId;
        private String title;
        private List<String> requiredSkills;
        private String experienceLevel;
        private String status;
        private String assignedUserId;
    }
}
