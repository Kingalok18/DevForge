package com.techie.microservices.matching.repository;

import com.techie.microservices.matching.model.MatchingUser;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatchingUserRepository extends MongoRepository<MatchingUser, String> {
}
