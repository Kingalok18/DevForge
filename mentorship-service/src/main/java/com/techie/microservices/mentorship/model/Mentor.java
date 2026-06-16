package com.techie.microservices.mentorship.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mentors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mentor {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId; // Keycloak UUID

    @Column(columnDefinition = "TEXT", nullable = false)
    private String specialties; // Comma-separated list

    @Column(name = "max_mentees")
    @Builder.Default
    private int maxMentees = 3;

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MentorshipSession> sessions = new ArrayList<>();
}
