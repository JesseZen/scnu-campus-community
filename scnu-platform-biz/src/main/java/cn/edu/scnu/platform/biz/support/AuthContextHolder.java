package cn.edu.scnu.platform.biz.support;

import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;

/**
 * 认证上下文持有器。
 *
 * @author Jesse Zen
 */
public final class AuthContextHolder {

    private static final ThreadLocal<CurrentUserInfoDTO> CURRENT_USER_HOLDER = new ThreadLocal<>();

    private AuthContextHolder() {
    }

    public static void setCurrentUser(CurrentUserInfoDTO currentUser) {
        CURRENT_USER_HOLDER.set(currentUser);
    }

    public static CurrentUserInfoDTO getCurrentUser() {
        return CURRENT_USER_HOLDER.get();
    }

    public static void clear() {
        CURRENT_USER_HOLDER.remove();
    }
}
