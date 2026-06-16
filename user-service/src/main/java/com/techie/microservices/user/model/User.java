package com.techie.microservices.user.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    private String id; // Matches Keycloak sub UUID

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", nullable = false)
    private ExperienceLevel experienceLevel;

    @Column(name = "availability_hours_per_week")
    private int availabilityHoursPerWeek;

    @Column(name = "reputation_score")
    private int reputationScore;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserLink> links = new ArrayList<>();

    public void addSkill(UserSkill skill) {
        skills.add(skill);
        skill.setUser(this);
    }

    public void removeSkill(UserSkill skill) {
        skills.remove(skill);
        skill.setUser(null);
    }

    public void addLink(UserLink link) {
        links.add(link);
        link.setUser(this);
    }

    public void removeLink(UserLink link) {
        links.remove(link);
        link.setUser(null);
    }
}
