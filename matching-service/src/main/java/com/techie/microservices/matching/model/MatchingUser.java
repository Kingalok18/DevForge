package com.techie.microservices.matching.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.util.List;

@Document(collection = "matching_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchingUser {
    @Id
    private String id;
    private String username;
    private String email;
    private String experienceLevel;
    private int availability;
    private int reputationScore;
    private List<String> skills;
}
