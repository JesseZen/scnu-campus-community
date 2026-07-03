CREATE TABLE post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(64) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    category VARCHAR(32) NOT NULL,
    author_id BIGINT NOT NULL,
    author_name VARCHAR(64) NOT NULL,
    author_avatar VARCHAR(255) NOT NULL,
    anonymous BOOLEAN NOT NULL,
    anonymous_name VARCHAR(64) NOT NULL,
    anonymous_avatar VARCHAR(255) NOT NULL,
    is_top BOOLEAN NOT NULL,
    is_essence BOOLEAN NOT NULL,
    status VARCHAR(16) NOT NULL,
    comment_count BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL
);

CREATE INDEX idx_post_status_create_time ON post (status, create_time);
CREATE INDEX idx_post_author_status ON post (author_id, status);
CREATE INDEX idx_post_category_status ON post (category, status);

CREATE TABLE post_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    image_url VARCHAR(512) NOT NULL,
    sort_order INT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    CONSTRAINT fk_post_image_post_id FOREIGN KEY (post_id) REFERENCES post (id)
);

CREATE INDEX idx_post_image_post_id_sort ON post_image (post_id, sort_order);
