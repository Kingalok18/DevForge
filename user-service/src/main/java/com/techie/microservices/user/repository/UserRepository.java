package com.techie.microservices.user.repository;

import com.techie.microservices.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository<User, String> {
    
    @Query("SELECT DISTINCT u FROM User u JOIN u.skills s WHERE LOWER(s.skillName) = LOWER(:skillName)")
    List<User> findBySkillName(@Param("skillName") String skillName);
}
