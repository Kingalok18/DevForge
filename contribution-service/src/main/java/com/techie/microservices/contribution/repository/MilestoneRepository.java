package com.techie.microservices.contribution.repository;

import com.techie.microservices.contribution.model.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findByProjectTrackerProjectId(String projectId);
}
