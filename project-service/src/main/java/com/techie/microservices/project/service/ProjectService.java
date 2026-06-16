package com.techie.microservices.project.service;

import com.techie.microservices.project.dto.*;
import com.techie.microservices.project.event.ProjectApplicationEvent;
import com.techie.microservices.project.event.ProjectEvent;
import com.techie.microservices.project.model.*;
import com.techie.microservices.project.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PROJECT_TOPIC = "project-events";
    private static final String APPLICATION_TOPIC = "project-application-events";

    public ProjectResponse createProject(String ownerId, ProjectRequest request) {
        log.info("Creating new project: {}", request.getTitle());
        
        List<ProjectRole> roles = new ArrayList<>();
        if (request.getRoles() != null) {
            for (ProjectRoleDto roleDto : request.getRoles()) {
                roles.add(ProjectRole.builder()
                        .roleId(UUID.randomUUID().toString())
                        .title(roleDto.getTitle())
                        .description(roleDto.getDescription())
                        .requiredSkills(roleDto.getRequiredSkills())
                        .experienceLevel(roleDto.getExperienceLevel() != null ? roleDto.getExperienceLevel() : "MID")
                        .status(RoleStatus.OPEN)
                        .build());
            }
        }

        Project project = Project.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .ownerId(ownerId)
                .status(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN)
                .roles(roles)
                .build();

        Project savedProject = projectRepository.save(project);
        log.info("Project created with ID: {}", savedProject.getId());

        // Publish Event
        publishProjectEvent(savedProject, "PROJECT_CREATED");

        return mapToResponse(savedProject);
    }

    public ProjectResponse updateProject(String ownerId, String projectId, ProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        if (!project.getOwnerId().equals(ownerId)) {
            throw new IllegalStateException("Only project owner can update project details");
        }

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }

        // Update roles list
        if (request.getRoles() != null) {
            // Keep existing assigned users or IDs if they exist
            List<ProjectRole> updatedRoles = new ArrayList<>();
            for (ProjectRoleDto roleDto : request.getRoles()) {
                if (roleDto.getRoleId() != null) {
                    // Find existing role
                    project.getRoles().stream()
                            .filter(r -> r.getRoleId().equals(roleDto.getRoleId()))
                            .findFirst()
                            .ifPresentOrElse(r -> {
                                r.setTitle(roleDto.getTitle());
                                r.setDescription(roleDto.getDescription());
                                r.setRequiredSkills(roleDto.getRequiredSkills());
                                r.setExperienceLevel(roleDto.getExperienceLevel());
                                if (roleDto.getStatus() != null) {
                                    r.setStatus(roleDto.getStatus());
                                }
                                updatedRoles.add(r);
                            }, () -> {
                                // Add as new role if ID mismatch but provided
                                updatedRoles.add(mapToRoleEntity(roleDto));
                            });
                } else {
                    // New role without ID
                    updatedRoles.add(mapToRoleEntity(roleDto));
                }
            }
            project.setRoles(updatedRoles);
        }

        project.setUpdatedAt(LocalDateTime.now());
        Project saved = projectRepository.save(project);
        log.info("Project updated: {}", projectId);

        publishProjectEvent(saved, "PROJECT_UPDATED");
        return mapToResponse(saved);
    }

    public ProjectResponse applyForRole(String applicantId, String projectId, ApplyRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        // Find the role
        ProjectRole role = project.getRoles().stream()
                .filter(r -> r.getRoleId().equals(request.getRoleId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Role not found in project: " + request.getRoleId()));

        if (role.getStatus() == RoleStatus.FILLED) {
            throw new IllegalStateException("Cannot apply, role is already filled");
        }

        // Check if already applied
        boolean alreadyApplied = project.getApplications().stream()
                .anyMatch(a -> a.getRoleId().equals(request.getRoleId()) && a.getApplicantId().equals(applicantId) && a.getStatus() == ApplicationStatus.PENDING);
        if (alreadyApplied) {
            throw new IllegalStateException("You have already applied for this role");
        }

        ProjectApplication application = ProjectApplication.builder()
                .applicationId(UUID.randomUUID().toString())
                .roleId(request.getRoleId())
                .applicantId(applicantId)
                .message(request.getMessage())
                .status(ApplicationStatus.PENDING)
                .build();

        project.getApplications().add(application);
        Project saved = projectRepository.save(project);
        log.info("Application submitted by user {} for role {} in project {}", applicantId, request.getRoleId(), projectId);

        // Publish Event
        publishApplicationEvent(saved, application, role, "APPLICATION_SUBMITTED");

        return mapToResponse(saved);
    }

    public ProjectResponse processApplication(String ownerId, String projectId, String applicationId, ApplicationStatus newStatus) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        if (!project.getOwnerId().equals(ownerId)) {
            throw new IllegalStateException("Only project owner can process applications");
        }

        ProjectApplication application = project.getApplications().stream()
                .filter(a -> a.getApplicationId().equals(applicationId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Application has already been processed");
        }

        ProjectRole role = project.getRoles().stream()
                .filter(r -> r.getRoleId().equals(application.getRoleId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Role for application not found"));

        application.setStatus(newStatus);

        if (newStatus == ApplicationStatus.APPROVED) {
            if (role.getStatus() == RoleStatus.FILLED) {
                throw new IllegalStateException("Role is already filled by another applicant");
            }
            role.setStatus(RoleStatus.FILLED);
            role.setAssignedUserId(application.getApplicantId());
            log.info("Approved application {}. Role {} assigned to user {}", applicationId, role.getRoleId(), application.getApplicantId());

            // Reject all other pending applications for this same role
            for (ProjectApplication app : project.getApplications()) {
                if (app.getRoleId().equals(role.getRoleId()) && app.getStatus() == ApplicationStatus.PENDING) {
                    app.setStatus(ApplicationStatus.REJECTED);
                    publishApplicationEvent(project, app, role, "APPLICATION_REJECTED");
                }
            }
        }

        Project saved = projectRepository.save(project);
        log.info("Application {} status updated to {}", applicationId, newStatus);

        publishApplicationEvent(saved, application, role, 
                newStatus == ApplicationStatus.APPROVED ? "APPLICATION_APPROVED" : "APPLICATION_REJECTED");

        if (newStatus == ApplicationStatus.APPROVED) {
            publishProjectEvent(saved, "PROJECT_UPDATED");
        }

        return mapToResponse(saved);
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ProjectResponse getProjectById(String id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        return mapToResponse(project);
    }

    private ProjectRole mapToRoleEntity(ProjectRoleDto dto) {
        return ProjectRole.builder()
                .roleId(dto.getRoleId() != null ? dto.getRoleId() : UUID.randomUUID().toString())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .requiredSkills(dto.getRequiredSkills())
                .experienceLevel(dto.getExperienceLevel() != null ? dto.getExperienceLevel() : "MID")
                .status(dto.getStatus() != null ? dto.getStatus() : RoleStatus.OPEN)
                .assignedUserId(dto.getAssignedUserId())
                .build();
    }

    private void publishProjectEvent(Project project, String eventType) {
        List<String> allRequiredSkills = project.getRoles().stream()
                .flatMap(r -> r.getRequiredSkills().stream())
                .distinct()
                .collect(Collectors.toList());

        List<ProjectEvent.ProjectRoleEventDto> roleEventDtos = project.getRoles().stream()
                .map(r -> ProjectEvent.ProjectRoleEventDto.builder()
                        .roleId(r.getRoleId())
                        .title(r.getTitle())
                        .requiredSkills(r.getRequiredSkills())
                        .experienceLevel(r.getExperienceLevel())
                        .status(r.getStatus().name())
                        .assignedUserId(r.getAssignedUserId())
                        .build())
                .collect(Collectors.toList());

        ProjectEvent event = ProjectEvent.builder()
                .projectId(project.getId())
                .title(project.getTitle())
                .ownerId(project.getOwnerId())
                .status(project.getStatus().name())
                .requiredSkills(allRequiredSkills)
                .roles(roleEventDtos)
                .eventType(eventType)
                .build();

        try {
            kafkaTemplate.send(PROJECT_TOPIC, project.getId(), event);
            log.info("Published ProjectEvent {} for project id {}", eventType, project.getId());
        } catch (Exception e) {
            log.error("Failed to publish ProjectEvent for project {}: {}", project.getId(), e.getMessage());
        }
    }

    private void publishApplicationEvent(Project project, ProjectApplication application, ProjectRole role, String eventType) {
        ProjectApplicationEvent event = ProjectApplicationEvent.builder()
                .applicationId(application.getApplicationId())
                .projectId(project.getId())
                .projectTitle(project.getTitle())
                .roleId(application.getRoleId())
                .roleTitle(role.getTitle())
                .applicantId(application.getApplicantId())
                .status(application.getStatus().name())
                .eventType(eventType)
                .build();

        try {
            kafkaTemplate.send(APPLICATION_TOPIC, application.getApplicationId(), event);
            log.info("Published ProjectApplicationEvent {} for app id {}", eventType, application.getApplicationId());
        } catch (Exception e) {
            log.error("Failed to publish ApplicationEvent for app {}: {}", application.getApplicationId(), e.getMessage());
        }
    }

    private ProjectResponse mapToResponse(Project project) {
        List<ProjectRoleDto> roleDtos = project.getRoles().stream()
                .map(r -> new ProjectRoleDto(r.getRoleId(), r.getTitle(), r.getDescription(), r.getRequiredSkills(), r.getExperienceLevel(), r.getStatus(), r.getAssignedUserId()))
                .collect(Collectors.toList());

        List<ProjectApplicationDto> applicationDtos = project.getApplications().stream()
                .map(a -> new ProjectApplicationDto(a.getApplicationId(), a.getRoleId(), a.getApplicantId(), a.getMessage(), a.getStatus(), a.getCreatedAt()))
                .collect(Collectors.toList());

        return ProjectResponse.builder()
                .id(project.getId())
                .title(project.getTitle())
                .description(project.getDescription())
                .ownerId(project.getOwnerId())
                .status(project.getStatus())
                .roles(roleDtos)
                .applications(applicationDtos)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
