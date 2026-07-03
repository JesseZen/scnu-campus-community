package cn.edu.scnu.platform.common.constant;

/**
 * 帖子常量。
 *
 * @author Jesse Zen
 */
public final class PostConstants {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;
    public static final int MAX_IMAGE_COUNT = 9;
    public static final String ANONYMOUS_NAME = "匿名用户";
    public static final String ANONYMOUS_AVATAR = AvatarConstants.ANONYMOUS_AVATAR_URL;
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private PostConstants() {
    }
}
