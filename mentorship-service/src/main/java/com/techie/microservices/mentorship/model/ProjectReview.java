package com.techie.microservices.mentorship.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mentor_id", nullable = false, length = 36)
    private String mentorId; // Mentor Keycloak UUID

    @Column(name = "project_id", nullable = false, length = 36)
    private String projectId; // Project UUID

    @Column(name = "review_text", columnDefinition = "TEXT", nullable = false)
    private String reviewText;

    @Column(nullable = false)
    private int rating; // 1 to 5

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
