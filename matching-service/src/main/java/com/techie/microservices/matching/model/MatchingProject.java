package com.techie.microservices.matching.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

import java.util.List;

@Document(collection = "matching_projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchingProject {
    @Id
    private String id;
    private String title;
    private String ownerId;
    private String status;
    private List<String> requiredSkills;
    private List<MatchingRole> roles;
}
