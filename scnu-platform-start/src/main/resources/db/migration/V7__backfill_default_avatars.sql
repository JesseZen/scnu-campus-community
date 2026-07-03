UPDATE user_account
SET avatar = CONCAT('/api/default-avatar?seed=', student_id, '&name=', name)
WHERE avatar IS NULL OR avatar = '';

UPDATE post
SET author_avatar = COALESCE((
    SELECT ua.avatar
    FROM user_account ua
    WHERE ua.id = post.author_id
), CONCAT('/api/default-avatar?seed=user-', author_id, '&name=用户'))
WHERE author_avatar IS NULL OR author_avatar = '';

UPDATE post
SET anonymous_avatar = '/api/default-avatar?seed=anonymous&name=匿'
WHERE anonymous_avatar IS NULL OR anonymous_avatar = '';

UPDATE post_comment
SET author_avatar = COALESCE((
    SELECT ua.avatar
    FROM user_account ua
    WHERE ua.id = post_comment.author_id
), CONCAT('/api/default-avatar?seed=user-', author_id, '&name=用户'))
WHERE author_avatar IS NULL OR author_avatar = '';

UPDATE post_comment
SET anonymous_avatar = '/api/default-avatar?seed=anonymous&name=匿'
WHERE anonymous_avatar IS NULL OR anonymous_avatar = '';
