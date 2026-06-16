CREATE TABLE mentors (
    user_id VARCHAR(36) PRIMARY KEY,
    specialties TEXT NOT NULL,
    max_mentees INT DEFAULT 3,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE mentorship_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mentor_id VARCHAR(36) NOT NULL,
    mentee_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    request_message TEXT,
    feedback TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_session_mentor FOREIGN KEY (mentor_id) REFERENCES mentors(user_id) ON DELETE CASCADE
);

CREATE TABLE project_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mentor_id VARCHAR(36) NOT NULL,
    project_id VARCHAR(36) NOT NULL,
    review_text TEXT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_mentor FOREIGN KEY (mentor_id) REFERENCES mentors(user_id) ON DELETE CASCADE
);
