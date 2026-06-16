package com.techie.microservices.mentorship.repository;

import com.techie.microservices.mentorship.model.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MentorRepository extends JpaRepository<Mentor, String> {
    List<Mentor> findByIsActiveTrue();
}
