package cn.edu.scnu.platform.biz.support;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

/**
 * JWT 令牌服务。
 *
 * @author Jesse Zen
 */
@Component
public class JwtTokenService {

    private final JwtProperties jwtProperties;

    public JwtTokenService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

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

    public CurrentUserInfoDTO parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(buildSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        CurrentUserInfoDTO currentUserInfoDTO = new CurrentUserInfoDTO();
        currentUserInfoDTO.setId(Long.valueOf(claims.getSubject()));
        currentUserInfoDTO.setStudentId(claims.get("studentId", String.class));
        currentUserInfoDTO.setIdentity(claims.get("identity", String.class));
        return currentUserInfoDTO;
    }

    private SecretKey buildSecretKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
