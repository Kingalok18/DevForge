package com.techie.microservices.contribution.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContributionResponse {
    private Long id;
    private Long taskId;
    private String userId;
    private int reputationPointsAwarded;
    private String approvedBy;
    private LocalDateTime approvedAt;
}
