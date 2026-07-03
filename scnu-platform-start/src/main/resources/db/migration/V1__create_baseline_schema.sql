CREATE TABLE user_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(32) NOT NULL,
    name VARCHAR(64) NOT NULL,
    phone VARCHAR(32) NOT NULL,
    identity VARCHAR(16) NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    avatar VARCHAR(255) NOT NULL,
    post_count BIGINT NOT NULL,
    comment_count BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL,
    CONSTRAINT uk_user_account_student_id UNIQUE (student_id)
);

CREATE TABLE upload_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    uploader_id BIGINT NOT NULL,
    upload_type VARCHAR(16) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(64) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_key VARCHAR(255) NOT NULL,
    public_url VARCHAR(512) NOT NULL,
    status VARCHAR(16) NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL
);
