package com.techie.microservices.contribution.repository;

import com.techie.microservices.contribution.model.ProjectTracker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectTrackerRepository extends JpaRepository<ProjectTracker, String> {
}
