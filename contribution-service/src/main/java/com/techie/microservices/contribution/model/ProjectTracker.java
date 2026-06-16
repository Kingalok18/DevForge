package com.techie.microservices.contribution.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "project_trackers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectTracker {

    @Id
    @Column(name = "project_id")
    private String projectId; // Matches MongoDB Project ID

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrackerStatus status;

    @OneToMany(mappedBy = "projectTracker", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Milestone> milestones = new ArrayList<>();
}
