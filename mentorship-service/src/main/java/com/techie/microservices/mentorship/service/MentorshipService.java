package com.techie.microservices.mentorship.service;

import com.techie.microservices.mentorship.dto.*;
import com.techie.microservices.mentorship.model.*;
import com.techie.microservices.mentorship.repository.MentorRepository;
import com.techie.microservices.mentorship.repository.MentorshipSessionRepository;
import com.techie.microservices.mentorship.repository.ProjectReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MentorshipService {

    private final MentorRepository mentorRepository;
    private final MentorshipSessionRepository sessionRepository;
    private final ProjectReviewRepository reviewRepository;

    public MentorResponse registerMentor(String userId, MentorRegistrationRequest request) {
        log.info("Registering developer {} as mentor", userId);
        
        String specialtiesString = String.join(",", request.getSpecialties());
        
        Mentor mentor = mentorRepository.findById(userId).orElseGet(() -> Mentor.builder().userId(userId).build());
        mentor.setSpecialties(specialtiesString);
        mentor.setMaxMentees(request.getMaxMentees() > 0 ? request.getMaxMentees() : 3);
        mentor.setActive(true);

        Mentor saved = mentorRepository.save(mentor);
        log.info("Mentor registration complete for user {}", userId);
        return mapToMentorResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MentorResponse> getActiveMentors() {
        return mentorRepository.findByIsActiveTrue().stream()
                .map(this::mapToMentorResponse)
                .collect(Collectors.toList());
    }

    public SessionResponse requestSession(String menteeId, MentorshipRequest request) {
        Mentor mentor = mentorRepository.findById(request.getMentorId())
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found with ID: " + request.getMentorId()));

        if (!mentor.isActive()) {
            throw new IllegalStateException("This mentor is currently inactive");
        }

        // Check if there are active sessions limit exceeded
        long activeSessionsCount = mentor.getSessions().stream()
                .filter(s -> s.getStatus() == SessionStatus.ACTIVE)
                .count();
        if (activeSessionsCount >= mentor.getMaxMentees()) {
            throw new IllegalStateException("Mentor has reached maximum active mentees capacity");
        }

        MentorshipSession session = MentorshipSession.builder()
                .mentor(mentor)
                .menteeId(menteeId)
                .status(SessionStatus.REQUESTED)
                .requestMessage(request.getRequestMessage())
                .build();

        MentorshipSession saved = sessionRepository.save(session);
        log.info("Mentorship requested from mentee {} to mentor {}", menteeId, request.getMentorId());
        return mapToSessionResponse(saved);
    }

    public SessionResponse processSession(String mentorId, Long sessionId, SessionStatus status, String feedback) {
        MentorshipSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (!session.getMentor().getUserId().equals(mentorId)) {
            throw new IllegalStateException("Only the requested mentor can process this session");
        }

        session.setStatus(status);
        if (feedback != null) {
            session.setFeedback(feedback);
        }

        MentorshipSession updated = sessionRepository.save(session);
        log.info("Mentorship session {} updated to status {}", sessionId, status);
        return mapToSessionResponse(updated);
    }

    public ProjectReview submitProjectReview(String mentorId, ProjectReviewRequest request) {
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Only registered mentors can submit project reviews"));

        ProjectReview review = ProjectReview.builder()
                .mentorId(mentorId)
                .projectId(request.getProjectId())
                .reviewText(request.getReviewText())
                .rating(request.getRating())
                .build();

        log.info("Mentor {} submitting review for project {}", mentorId, request.getProjectId());
        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<ProjectReview> getProjectReviews(String projectId) {
        return reviewRepository.findByProjectId(projectId);
    }

    private MentorResponse mapToMentorResponse(Mentor mentor) {
        List<String> specialties = Arrays.asList(mentor.getSpecialties().split(","));
        return MentorResponse.builder()
                .userId(mentor.getUserId())
                .specialties(specialties)
                .maxMentees(mentor.getMaxMentees())
                .isActive(mentor.isActive())
                .build();
    }

    private SessionResponse mapToSessionResponse(MentorshipSession session) {
        return SessionResponse.builder()
                .id(session.getId())
                .mentorId(session.getMentor().getUserId())
                .menteeId(session.getMenteeId())
                .status(session.getStatus())
                .requestMessage(session.getRequestMessage())
                .feedback(session.getFeedback())
                .createdAt(session.getCreatedAt())
                .build();
    }
}
