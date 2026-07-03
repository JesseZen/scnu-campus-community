CREATE TABLE user_notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_user_id BIGINT NOT NULL,
    actor_user_id BIGINT,
    type VARCHAR(16) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(512) NOT NULL,
    post_id BIGINT,
    is_read BOOLEAN NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL
);

CREATE INDEX idx_user_notification_recipient_create_time
    ON user_notification (recipient_user_id, create_time DESC, id DESC);

CREATE INDEX idx_user_notification_recipient_is_read
    ON user_notification (recipient_user_id, is_read);
