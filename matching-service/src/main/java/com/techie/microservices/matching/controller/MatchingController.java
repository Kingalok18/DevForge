package com.techie.microservices.matching.controller;

import com.techie.microservices.matching.dto.ContributorRecommendation;
import com.techie.microservices.matching.dto.ProjectRecommendation;
import com.techie.microservices.matching.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
@Slf4j
public class MatchingController {

    private final MatchingService matchingService;

    @GetMapping("/projects/{projectId}/roles/{roleId}/candidates")
    @ResponseStatus(HttpStatus.OK)
    public List<ContributorRecommendation> getCandidatesForRole(
            @PathVariable("projectId") String projectId,
            @PathVariable("roleId") String roleId) {
        log.info("Fetching candidates recommendation for project: {}, role: {}", projectId, roleId);
        return matchingService.getRecommendationsForRole(projectId, roleId);
    }

    @GetMapping("/users/recommendations")
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectRecommendation> getProjectRecommendations(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Fetching project recommendations for user: {}", userId);
        return matchingService.getRecommendationsForUser(userId);
    }
}
