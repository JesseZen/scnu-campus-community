package cn.edu.scnu.platform.common.constant;

/**
 * 评论常量。
 *
 * @author Jesse Zen
 */
public final class CommentConstants {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;
    public static final int MAX_IMAGE_COUNT = 3;
    public static final int MAX_CONTENT_LENGTH = 500;
    public static final Long ROOT_PARENT_ID = 0L;
    public static final String ANONYMOUS_NAME = "匿名用户";
    public static final String ANONYMOUS_AVATAR = AvatarConstants.ANONYMOUS_AVATAR_URL;
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_DELETED = "deleted";
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private CommentConstants() {
    }
}
