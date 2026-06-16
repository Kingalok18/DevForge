package com.techie.microservices.contribution.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReputationEvent {
    private String userId;
    private int points;
    private String reason;
}
