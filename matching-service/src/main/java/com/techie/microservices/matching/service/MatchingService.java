package com.techie.microservices.matching.service;

import com.techie.microservices.matching.dto.ContributorRecommendation;
import com.techie.microservices.matching.dto.ProjectRecommendation;
import com.techie.microservices.matching.model.MatchingProject;
import com.techie.microservices.matching.model.MatchingRole;
import com.techie.microservices.matching.model.MatchingUser;
import com.techie.microservices.matching.repository.MatchingProjectRepository;
import com.techie.microservices.matching.repository.MatchingUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingService {

    private final MatchingUserRepository userRepository;
    private final MatchingProjectRepository projectRepository;

    public List<ContributorRecommendation> getRecommendationsForRole(String projectId, String roleId) {
        MatchingProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        MatchingRole role = project.getRoles().stream()
                .filter(r -> r.getRoleId().equals(roleId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Role not found in project: " + roleId));

        if (!"OPEN".equals(role.getStatus())) {
            log.info("Role {} is already filled", roleId);
            return Collections.emptyList();
        }

        List<MatchingUser> allUsers = userRepository.findAll();
        List<ContributorRecommendation> recommendations = new ArrayList<>();

        for (MatchingUser user : allUsers) {
            // Owner cannot apply for their own project roles
            if (user.getId().equals(project.getOwnerId())) {
                continue;
            }

            double skillScore = calculateSkillOverlap(user.getSkills(), role.getRequiredSkills());
            double expScore = calculateExperienceScore(user.getExperienceLevel(), role.getExperienceLevel());
            double availScore = user.getAvailability() >= 10 ? 1.0 : 0.5;
            double repScore = Math.min(user.getReputationScore() / 500.0, 1.0);

            // Weights
            double totalScore = (skillScore * 0.40) + (expScore * 0.30) + (availScore * 0.15) + (repScore * 0.15);
            totalScore = Math.round(totalScore * 100.0) / 100.0; // Round to 2 decimal places

            if (totalScore >= 0.20) { // Threshold for inclusion
                List<String> matchingSkills = user.getSkills().stream()
                        .filter(s -> role.getRequiredSkills().stream().anyMatch(rs -> rs.equalsIgnoreCase(s)))
                        .collect(Collectors.toList());

                List<String> reasons = new ArrayList<>();
                if (skillScore > 0.7) reasons.add("Strong skill set match");
                if (expScore == 1.0) reasons.add("Perfect experience level alignment");
                if (repScore > 0.5) reasons.add("Highly reputable contributor");
                if (user.getAvailability() >= 15) reasons.add("High availability (15+ hours/week)");
                if (reasons.isEmpty()) reasons.add("Suitable general background");

                recommendations.add(ContributorRecommendation.builder()
                        .userId(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .matchScore(totalScore)
                        .matchReasons(reasons)
                        .reputationScore(user.getReputationScore())
                        .experienceLevel(user.getExperienceLevel())
                        .matchingSkills(matchingSkills)
                        .build());
            }
        }

        // Sort descending by score
        recommendations.sort(Comparator.comparingDouble(ContributorRecommendation::getMatchScore).reversed());
        return recommendations.stream().limit(5).collect(Collectors.toList());
    }

    public List<ProjectRecommendation> getRecommendationsForUser(String userId) {
        MatchingUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        List<MatchingProject> openProjects = projectRepository.findAll().stream()
                .filter(p -> "OPEN".equals(p.getStatus()))
                .collect(Collectors.toList());

        List<ProjectRecommendation> recommendations = new ArrayList<>();

        for (MatchingProject project : openProjects) {
            // Ignore own projects
            if (project.getOwnerId().equals(userId)) {
                continue;
            }

            for (MatchingRole role : project.getRoles()) {
                if (!"OPEN".equals(role.getStatus())) {
                    continue;
                }

                double skillScore = calculateSkillOverlap(user.getSkills(), role.getRequiredSkills());
                double expScore = calculateExperienceScore(user.getExperienceLevel(), role.getExperienceLevel());
                double availScore = user.getAvailability() >= 10 ? 1.0 : 0.5;
                double repScore = Math.min(user.getReputationScore() / 500.0, 1.0);

                double totalScore = (skillScore * 0.40) + (expScore * 0.30) + (availScore * 0.15) + (repScore * 0.15);
                totalScore = Math.round(totalScore * 100.0) / 100.0;

                if (totalScore >= 0.25) { // Filter out weak matches
                    List<String> matchingSkills = user.getSkills().stream()
                            .filter(s -> role.getRequiredSkills().stream().anyMatch(rs -> rs.equalsIgnoreCase(s)))
                            .collect(Collectors.toList());

                    List<String> missingSkills = role.getRequiredSkills().stream()
                            .filter(rs -> user.getSkills().stream().noneMatch(s -> s.equalsIgnoreCase(rs)))
                            .collect(Collectors.toList());

                    List<String> reasons = new ArrayList<>();
                    if (skillScore > 0.7) reasons.add("Matches required skills: " + String.join(", ", matchingSkills));
                    if (expScore == 1.0) reasons.add("Matches experience level");
                    if (reasons.isEmpty()) reasons.add("Good potential project overlap");

                    recommendations.add(ProjectRecommendation.builder()
                            .projectId(project.getId())
                            .projectTitle(project.getTitle())
                            .roleId(role.getRoleId())
                            .roleTitle(role.getTitle())
                            .matchScore(totalScore)
                            .matchReasons(reasons)
                            .matchingSkills(matchingSkills)
                            .missingSkills(missingSkills)
                            .build());
                }
            }
        }

        recommendations.sort(Comparator.comparingDouble(ProjectRecommendation::getMatchScore).reversed());
        return recommendations.stream().limit(5).collect(Collectors.toList());
    }

    private double calculateSkillOverlap(List<String> userSkills, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 1.0;
        }
        if (userSkills == null || userSkills.isEmpty()) {
            return 0.0;
        }

        long matchedCount = requiredSkills.stream()
                .filter(req -> userSkills.stream().anyMatch(u -> u.equalsIgnoreCase(req)))
                .count();

        return (double) matchedCount / requiredSkills.size();
    }

    private double calculateExperienceScore(String userLevel, String roleLevel) {
        if (userLevel == null || roleLevel == null) {
            return 0.5;
        }

        if (userLevel.equalsIgnoreCase(roleLevel)) {
            return 1.0;
        }

        // Slight penalties for mismatched experience levels
        if ("SENIOR".equalsIgnoreCase(userLevel) && "MID".equalsIgnoreCase(roleLevel)) return 0.8;
        if ("SENIOR".equalsIgnoreCase(userLevel) && "JUNIOR".equalsIgnoreCase(roleLevel)) return 0.5;
        if ("MID".equalsIgnoreCase(userLevel) && "SENIOR".equalsIgnoreCase(roleLevel)) return 0.6;
        if ("MID".equalsIgnoreCase(userLevel) && "JUNIOR".equalsIgnoreCase(roleLevel)) return 0.8;
        if ("JUNIOR".equalsIgnoreCase(userLevel) && "MID".equalsIgnoreCase(roleLevel)) return 0.4;
        if ("JUNIOR".equalsIgnoreCase(userLevel) && "SENIOR".equalsIgnoreCase(roleLevel)) return 0.1;

        return 0.2;
    }
}
