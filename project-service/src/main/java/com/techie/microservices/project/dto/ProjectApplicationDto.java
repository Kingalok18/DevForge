package com.techie.microservices.project.dto;

import com.techie.microservices.project.model.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectApplicationDto {
    private String applicationId;
    private String roleId;
    private String applicantId;
    private String message;
    private ApplicationStatus status;
    private LocalDateTime createdAt;
}
