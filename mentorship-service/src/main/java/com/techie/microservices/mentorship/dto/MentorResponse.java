package com.techie.microservices.mentorship.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorResponse {
    private String userId;
    private List<String> specialties;
    private int maxMentees;
    private boolean isActive;
}
