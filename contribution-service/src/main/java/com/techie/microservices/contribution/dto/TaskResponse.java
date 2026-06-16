package com.techie.microservices.contribution.dto;

import com.techie.microservices.contribution.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private String assignedUserId;
    private TaskStatus status;
    private String githubPullRequestUrl;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
