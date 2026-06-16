package com.techie.microservices.mentorship.controller;

import com.techie.microservices.mentorship.dto.*;
import com.techie.microservices.mentorship.model.*;
import com.techie.microservices.mentorship.service.MentorshipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mentorship")
@RequiredArgsConstructor
@Slf4j
public class MentorshipController {

    private final MentorshipService mentorshipService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.OK)
    public MentorResponse registerMentor(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestBody MentorRegistrationRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Registering user {} as mentor", userId);
        return mentorshipService.registerMentor(userId, request);
    }

    @GetMapping("/mentors")
    @ResponseStatus(HttpStatus.OK)
    public List<MentorResponse> getMentors() {
        log.info("Fetching active mentors");
        return mentorshipService.getActiveMentors();
    }

    @PostMapping("/request")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse requestSession(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestBody MentorshipRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} requesting mentorship session from {}", userId, request.getMentorId());
        return mentorshipService.requestSession(userId, request);
    }

    @PutMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.OK)
    public SessionResponse processSession(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @PathVariable("id") Long sessionId,
            @RequestParam("status") SessionStatus status,
            @RequestParam(value = "feedback", required = false) String feedback) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} processing mentorship session {}", userId, sessionId);
        return mentorshipService.processSession(userId, sessionId, status, feedback);
    }

    @PostMapping("/projects/review")
    @ResponseStatus(HttpStatus.OK)
    public ProjectReview submitReview(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestBody ProjectReviewRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} submitting review for project {}", userId, request.getProjectId());
        return mentorshipService.submitProjectReview(userId, request);
    }

    @GetMapping("/projects/{projectId}/reviews")
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectReview> getProjectReviews(@PathVariable("projectId") String projectId) {
        log.info("Fetching reviews for project {}", projectId);
        return mentorshipService.getProjectReviews(projectId);
    }
}
