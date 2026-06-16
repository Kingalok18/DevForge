package com.techie.microservices.contribution.service;

import com.techie.microservices.contribution.dto.MilestoneRequest;
import com.techie.microservices.contribution.dto.TaskRequest;
import com.techie.microservices.contribution.dto.TaskResponse;
import com.techie.microservices.contribution.dto.ContributionResponse;
import com.techie.microservices.contribution.event.ReputationEvent;
import com.techie.microservices.contribution.model.*;
import com.techie.microservices.contribution.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ContributionService {

    private final ProjectTrackerRepository trackerRepository;
    private final MilestoneRepository milestoneRepository;
    private final TaskRepository taskRepository;
    private final ContributionRepository contributionRepository;
    private final KafkaTemplate<String, ReputationEvent> kafkaTemplate;

    private static final String REPUTATION_TOPIC = "reputation-events";

    public ProjectTracker ensureTrackerExists(String projectId) {
        return trackerRepository.findById(projectId).orElseGet(() -> {
            log.info("Creating local ProjectTracker representation for project {}", projectId);
            ProjectTracker tracker = ProjectTracker.builder()
                    .projectId(projectId)
                    .status(TrackerStatus.ACTIVE)
                    .build();
            return trackerRepository.save(tracker);
        });
    }

    public Milestone createMilestone(String projectId, MilestoneRequest request) {
        ProjectTracker tracker = ensureTrackerExists(projectId);
        
        Milestone milestone = Milestone.builder()
                .projectTracker(tracker)
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(MilestoneStatus.PENDING)
                .build();
        
        log.info("Created milestone '{}' for project {}", request.getTitle(), projectId);
        return milestoneRepository.save(milestone);
    }

    public TaskResponse createTask(Long milestoneId, TaskRequest request) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found: " + milestoneId));

        Task task = Task.builder()
                .milestone(milestone)
                .title(request.getTitle())
                .description(request.getDescription())
                .assignedUserId(request.getAssignedUserId())
                .status(request.getAssignedUserId() != null ? TaskStatus.IN_PROGRESS : TaskStatus.TODO)
                .build();

        Task saved = taskRepository.save(task);
        log.info("Created task '{}' under milestone {}", request.getTitle(), milestoneId);
        return mapToTaskResponse(saved);
    }

    public TaskResponse assignTask(Long taskId, String userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        task.setAssignedUserId(userId);
        task.setStatus(TaskStatus.IN_PROGRESS);
        Task updated = taskRepository.save(task);
        log.info("Assigned task {} to user {}", taskId, userId);
        return mapToTaskResponse(updated);
    }

    public TaskResponse updateTaskStatus(Long taskId, TaskStatus status, String prUrl) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));

        task.setStatus(status);
        if (prUrl != null) {
            task.setGithubPullRequestUrl(prUrl);
        }
        if (status == TaskStatus.DONE) {
            task.setCompletedAt(LocalDateTime.now());
        }
        Task updated = taskRepository.save(task);
        log.info("Updated status of task {} to {}", taskId, status);
        return mapToTaskResponse(updated);
    }

    public ContributionResponse approveContribution(Long taskId, String ownerId, int points) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));

        if (task.getStatus() != TaskStatus.DONE && task.getStatus() != TaskStatus.IN_REVIEW) {
            throw new IllegalStateException("Cannot approve contribution, task status must be IN_REVIEW or DONE");
        }

        if (task.getAssignedUserId() == null) {
            throw new IllegalStateException("Cannot approve contribution, task is not assigned to any developer");
        }

        // Check if contribution already exists for this task
        contributionRepository.findAll().stream()
                .filter(c -> c.getTask().getId().equals(taskId))
                .findFirst()
                .ifPresent(c -> {
                    throw new IllegalStateException("Contribution already approved for this task");
                });

        task.setStatus(TaskStatus.DONE);
        task.setCompletedAt(LocalDateTime.now());
        taskRepository.save(task);

        Contribution contribution = Contribution.builder()
                .task(task)
                .userId(task.getAssignedUserId())
                .reputationPointsAwarded(points)
                .approvedBy(ownerId)
                .build();

        Contribution saved = contributionRepository.save(contribution);
        log.info("Approved contribution for task {}. Awarded {} points to user {}", taskId, points, task.getAssignedUserId());

        // Publish Reputation Event
        ReputationEvent event = ReputationEvent.builder()
                .userId(task.getAssignedUserId())
                .points(points)
                .reason("Completed task: " + task.getTitle())
                .build();

        try {
            kafkaTemplate.send(REPUTATION_TOPIC, task.getAssignedUserId(), event);
            log.info("Published ReputationEvent to Kafka for user {}", task.getAssignedUserId());
        } catch (Exception e) {
            log.error("Failed to publish ReputationEvent for user {}: {}", task.getAssignedUserId(), e.getMessage());
        }

        return ContributionResponse.builder()
                .id(saved.getId())
                .taskId(saved.getTask().getId())
                .userId(saved.getUserId())
                .reputationPointsAwarded(saved.getReputationPointsAwarded())
                .approvedBy(saved.getApprovedBy())
                .approvedAt(saved.getApprovedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<Milestone> getMilestonesForProject(String projectId) {
        return milestoneRepository.findByProjectTrackerProjectId(projectId);
    }

    private TaskResponse mapToTaskResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .assignedUserId(task.getAssignedUserId())
                .status(task.getStatus())
                .githubPullRequestUrl(task.getGithubPullRequestUrl())
                .createdAt(task.getCreatedAt())
                .completedAt(task.getCompletedAt())
                .build();
    }
}
