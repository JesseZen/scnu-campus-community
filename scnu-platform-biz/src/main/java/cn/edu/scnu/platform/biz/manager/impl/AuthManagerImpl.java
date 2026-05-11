package cn.edu.scnu.platform.biz.manager.impl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import cn.edu.scnu.platform.biz.manager.AuthManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 认证域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class AuthManagerImpl implements AuthManager {

    private final JwtProperties jwtProperties;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public AuthManagerImpl(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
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
        Instant now = Instant.now();
        Instant expirationAt = now.plusSeconds(jwtProperties.getExpirationMinutes().longValue() * 60L);
        return Jwts.builder()
                .subject(String.valueOf(userAccountDO.getId()))
                .claim("studentId", userAccountDO.getStudentId())
                .claim("identity", userAccountDO.getIdentity())
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expirationAt))
                .signWith(buildSecretKey())
                .compact();
    }

    private SecretKey buildSecretKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
