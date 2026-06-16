package com.techie.microservices.mentorship.repository;

import com.techie.microservices.mentorship.model.ProjectReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectReviewRepository extends JpaRepository<ProjectReview, Long> {
    List<ProjectReview> findByProjectId(String projectId);
    List<ProjectReview> findByMentorId(String mentorId);
}
