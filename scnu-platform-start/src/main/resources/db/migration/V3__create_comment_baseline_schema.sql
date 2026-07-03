CREATE TABLE post_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    parent_id BIGINT NOT NULL,
    reply_to_user_id BIGINT,
    reply_to_name VARCHAR(64),
    content VARCHAR(1000) NOT NULL,
    author_id BIGINT NOT NULL,
    author_name VARCHAR(64) NOT NULL,
    author_avatar VARCHAR(255) NOT NULL,
    anonymous BOOLEAN NOT NULL,
    anonymous_name VARCHAR(64) NOT NULL,
    anonymous_avatar VARCHAR(255) NOT NULL,
    status VARCHAR(16) NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL
);

CREATE INDEX idx_post_comment_post_status_create_time ON post_comment (post_id, status, create_time, id);
CREATE INDEX idx_post_comment_parent_status_create_time ON post_comment (parent_id, status, create_time, id);

CREATE TABLE comment_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    comment_id BIGINT NOT NULL,
    image_url VARCHAR(512) NOT NULL,
    sort_order INT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    CONSTRAINT fk_comment_image_comment_id FOREIGN KEY (comment_id) REFERENCES post_comment (id)
);

CREATE INDEX idx_comment_image_comment_id_sort ON comment_image (comment_id, sort_order);
