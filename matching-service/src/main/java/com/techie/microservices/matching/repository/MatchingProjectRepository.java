package com.techie.microservices.matching.repository;

import com.techie.microservices.matching.model.MatchingProject;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatchingProjectRepository extends MongoRepository<MatchingProject, String> {
}
