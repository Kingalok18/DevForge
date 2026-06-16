CREATE TABLE project_trackers (
    project_id VARCHAR(36) PRIMARY KEY,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    due_date DATE,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_milestone_project FOREIGN KEY (project_id) REFERENCES project_trackers(project_id) ON DELETE CASCADE
);

CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    milestone_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    assigned_user_id VARCHAR(36),
    status VARCHAR(20) NOT NULL,
    github_pull_request_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_task_milestone FOREIGN KEY (milestone_id) REFERENCES milestones(id) ON DELETE CASCADE
);

CREATE TABLE contributions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    reputation_points_awarded INT NOT NULL,
    approved_by VARCHAR(36) NOT NULL,
    approved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_contrib_task FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
);
