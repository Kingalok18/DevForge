package com.techie.microservices.project.controller;

import com.techie.microservices.project.dto.ApplyRequest;
import com.techie.microservices.project.dto.ProjectRequest;
import com.techie.microservices.project.dto.ProjectResponse;
import com.techie.microservices.project.model.ApplicationStatus;
import com.techie.microservices.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Slf4j
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectResponse> getAllProjects() {
        log.info("Fetching all projects");
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse getProjectById(@PathVariable("id") String id) {
        log.info("Fetching project details for project ID: {}", id);
        return projectService.getProjectById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestBody ProjectRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Creating project for user: {}", userId);
        return projectService.createProject(userId, request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse updateProject(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @PathVariable("id") String projectId,
            @RequestBody ProjectRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Updating project {} for user: {}", projectId, userId);
        return projectService.updateProject(userId, projectId, request);
    }

    @PostMapping("/{id}/apply")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse applyForRole(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @PathVariable("id") String projectId,
            @RequestBody ApplyRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} applying for role {} in project {}", userId, request.getRoleId(), projectId);
        return projectService.applyForRole(userId, projectId, request);
    }

    @PutMapping("/{id}/applications/{appId}")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse processApplication(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @PathVariable("id") String projectId,
            @PathVariable("appId") String applicationId,
            @RequestParam("status") ApplicationStatus status) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("User {} updating application {} to {} in project {}", userId, applicationId, status, projectId);
        return projectService.processApplication(userId, projectId, applicationId, status);
    }
}
