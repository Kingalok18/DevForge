package com.techie.microservices.contribution.controller;

import com.techie.microservices.contribution.dto.ContributionResponse;
import com.techie.microservices.contribution.dto.MilestoneRequest;
import com.techie.microservices.contribution.dto.TaskRequest;
import com.techie.microservices.contribution.dto.TaskResponse;
import com.techie.microservices.contribution.model.Milestone;
import com.techie.microservices.contribution.model.TaskStatus;
import com.techie.microservices.contribution.service.ContributionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contributions")
@RequiredArgsConstructor
@Slf4j
public class ContributionController {

    private final ContributionService contributionService;

    @PostMapping("/projects/{projectId}/milestones")
    @ResponseStatus(HttpStatus.CREATED)
    public Milestone createMilestone(
            @PathVariable("projectId") String projectId,
            @RequestBody MilestoneRequest request) {
        log.info("Request to create milestone for project: {}", projectId);
        return contributionService.createMilestone(projectId, request);
    }

    @GetMapping("/projects/{projectId}/milestones")
    @ResponseStatus(HttpStatus.OK)
    public List<Milestone> getMilestones(@PathVariable("projectId") String projectId) {
        log.info("Request to fetch milestones for project: {}", projectId);
        return contributionService.getMilestonesForProject(projectId);
    }

    @PostMapping("/milestones/{milestoneId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @PathVariable("milestoneId") Long milestoneId,
            @RequestBody TaskRequest request) {
        log.info("Request to create task under milestone: {}", milestoneId);
        return contributionService.createTask(milestoneId, request);
    }

    @PutMapping("/tasks/{taskId}/assign")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse assignTask(
            @PathVariable("taskId") Long taskId,
            @RequestParam("userId") String userId) {
        log.info("Request to assign task {} to user {}", taskId, userId);
        return contributionService.assignTask(taskId, userId);
    }

    @PutMapping("/tasks/{taskId}/status")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse updateTaskStatus(
            @PathVariable("taskId") Long taskId,
            @RequestParam("status") TaskStatus status,
            @RequestParam(value = "githubPullRequestUrl", required = false) String prUrl) {
        log.info("Request to update task {} status to {}", taskId, status);
        return contributionService.updateTaskStatus(taskId, status, prUrl);
    }

    @PostMapping("/tasks/{taskId}/approve")
    @ResponseStatus(HttpStatus.OK)
    public ContributionResponse approveContribution(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @PathVariable("taskId") Long taskId,
            @RequestParam(value = "points", defaultValue = "10") int points) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} approving contribution for task {}", userId, taskId);
        return contributionService.approveContribution(taskId, userId, points);
    }
}
