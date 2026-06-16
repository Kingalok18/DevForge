package com.techie.microservices.mentorship.dto;

import com.techie.microservices.mentorship.model.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionResponse {
    private Long id;
    private String mentorId;
    private String menteeId;
    private SessionStatus status;
    private String requestMessage;
    private String feedback;
    private LocalDateTime createdAt;
}
