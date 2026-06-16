package com.techie.microservices.user.dto;

import com.techie.microservices.user.model.Proficiency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSkillDto {
    private String skillName;
    private Proficiency proficiency;
}
