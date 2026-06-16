package com.techie.microservices.mentorship.repository;

import com.techie.microservices.mentorship.model.MentorshipSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MentorshipSessionRepository extends JpaRepository<MentorshipSession, Long> {
    List<MentorshipSession> findByMenteeId(String menteeId);
    List<MentorshipSession> findByMentorUserId(String mentorId);
}
