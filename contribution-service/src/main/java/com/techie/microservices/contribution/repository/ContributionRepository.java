package com.techie.microservices.contribution.repository;

import com.techie.microservices.contribution.model.Contribution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContributionRepository extends JpaRepository<Contribution, Long> {
    List<Contribution> findByUserId(String userId);
}
