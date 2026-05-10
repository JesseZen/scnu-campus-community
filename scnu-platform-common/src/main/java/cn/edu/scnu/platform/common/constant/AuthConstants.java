package cn.edu.scnu.platform.common.constant;

/**
 * 认证相关常量定义。
 *
 * @author Jesse Zen
 */
public final class AuthConstants {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String CURRENT_USER_REQUEST_ATTRIBUTE = "currentUser";
    public static final String CURRENT_USER_TRACE_KEY = "currentUserId";
    public static final String AUTH_LOGIN_PATH = "/api/auth/login";
    public static final String AUTH_REGISTER_PATH = "/api/auth/register";
    public static final String HEALTH_CHECK_PATH = "/api/health";

    private AuthConstants() {
    }
}
