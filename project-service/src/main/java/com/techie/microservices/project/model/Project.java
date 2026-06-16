package com.techie.microservices.project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    private String id;
    private String title;
    private String description;
    private String ownerId;
    private ProjectStatus status;

    @Builder.Default
    private List<ProjectRole> roles = new ArrayList<>();

    @Builder.Default
    private List<ProjectApplication> applications = new ArrayList<>();

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
