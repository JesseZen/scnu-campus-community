package cn.edu.scnu.platform.common.constant;

/**
 * 通知常量。
 *
 * @author Jesse Zen
 */
public final class NotificationConstants {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;
    public static final Boolean DEFAULT_READ = Boolean.FALSE;
    public static final String COMMENT_TITLE = "评论通知";
    public static final String REPLY_TITLE = "回复通知";
    public static final String SYSTEM_TITLE = "系统通知";
    public static final String COMMENT_CONTENT_TEMPLATE = "%s 评论了你的帖子";
    public static final String REPLY_CONTENT_TEMPLATE = "%s 回复了你的评论";
    public static final String SYSTEM_CONTENT_TEMPLATE = "%s";
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private NotificationConstants() {
    }
}
