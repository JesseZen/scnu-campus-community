package cn.edu.scnu.platform.common.constant;

/**
 * 头像常量定义。
 *
 * @author Jesse Zen
 */
public final class AvatarConstants {

    public static final String DEFAULT_AVATAR_PATH = "/api/default-avatar";
    public static final String DEFAULT_USER_AVATAR_NAME = "用户";
    public static final String DEFAULT_USER_AVATAR_SEED = "default";
    public static final String ANONYMOUS_AVATAR_NAME = "匿";
    public static final String ANONYMOUS_AVATAR_SEED = "anonymous";
    public static final String ANONYMOUS_AVATAR_URL = DEFAULT_AVATAR_PATH
            + "?seed=" + ANONYMOUS_AVATAR_SEED
            + "&name=" + ANONYMOUS_AVATAR_NAME;

    private AvatarConstants() {
    }
}
