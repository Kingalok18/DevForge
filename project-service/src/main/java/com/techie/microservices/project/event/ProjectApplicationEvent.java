package com.techie.microservices.project.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectApplicationEvent {
    private String applicationId;
    private String projectId;
    private String projectTitle;
    private String roleId;
    private String roleTitle;
    private String applicantId;
    private String status; // PENDING, APPROVED, REJECTED
    private String eventType; // APPLICATION_SUBMITTED, APPLICATION_APPROVED, APPLICATION_REJECTED
}
