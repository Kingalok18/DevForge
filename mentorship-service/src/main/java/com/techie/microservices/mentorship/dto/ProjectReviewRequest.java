package com.techie.microservices.mentorship.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectReviewRequest {
    private String projectId;
    private String reviewText;
    private int rating;
}
