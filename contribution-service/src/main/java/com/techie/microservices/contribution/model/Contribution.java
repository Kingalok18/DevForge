package com.techie.microservices.contribution.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "contributions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "reputation_points_awarded", nullable = false)
    private int reputationPointsAwarded;

    @Column(name = "approved_by", nullable = false, length = 36)
    private String approvedBy; // Project Owner UUID

    @Column(name = "approved_at", insertable = false, updatable = false)
    private LocalDateTime approvedAt;
}
