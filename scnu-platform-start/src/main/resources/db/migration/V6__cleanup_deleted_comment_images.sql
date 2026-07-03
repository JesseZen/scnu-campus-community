DELETE FROM comment_image
WHERE comment_id IN (
    SELECT id
    FROM post_comment
    WHERE status = 'deleted'
);
