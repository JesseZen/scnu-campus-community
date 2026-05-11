package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.manager.AuthManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 认证域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class AuthManagerImpl implements AuthManager {

    private final JwtTokenService jwtTokenService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public AuthManagerImpl(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public String encodePassword(String rawPassword) {
        return bCryptPasswordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return bCryptPasswordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String generateToken(UserAccountDO userAccountDO) {
        return jwtTokenService.generateToken(userAccountDO);
    }
}
