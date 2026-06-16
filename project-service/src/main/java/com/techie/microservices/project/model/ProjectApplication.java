package com.techie.microservices.project.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectApplication {
    private String applicationId;
    private String roleId;
    private String applicantId;
    private String message;
    private ApplicationStatus status;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
