package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;

/**
 * 认证域管理器。
 *
 * @author Jesse Zen
 */
public interface AuthManager {

    /**
     * 对密码进行加密。
     *
     * @param rawPassword 明文密码
     * @return 密文
     */
    String encodePassword(String rawPassword);

    /**
     * 校验密码是否匹配。
     *
     * @param rawPassword 明文密码
     * @param encodedPassword 密文密码
     * @return 是否匹配
     */
    boolean matchesPassword(String rawPassword, String encodedPassword);

    /**
     * 生成用户登录令牌。
     *
     * @param userAccountDO 用户账号
     * @return JWT 令牌
     */
    String generateToken(UserAccountDO userAccountDO);
}
