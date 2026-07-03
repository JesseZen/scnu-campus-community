ALTER TABLE comment_image
    ADD COLUMN uploader_id BIGINT NOT NULL;

CREATE INDEX idx_comment_image_uploader_id_create_time
    ON comment_image (uploader_id, create_time DESC, id DESC);
