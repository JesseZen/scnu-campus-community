package cn.edu.scnu.platform.biz.config;

import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.constant.AvatarConstants;
import cn.edu.scnu.platform.common.constant.AuthConstants;
import cn.edu.scnu.platform.common.constant.UploadConstants;
import cn.edu.scnu.platform.common.exception.AuthException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 认证拦截器。
 *
 * @author Jesse Zen
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtTokenService jwtTokenService;

    public AuthInterceptor(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (isWhitelisted(request)) {
            return true;
        }
        String authorization = request.getHeader(AuthConstants.AUTHORIZATION_HEADER);
        if (authorization == null || !authorization.startsWith(AuthConstants.BEARER_PREFIX)) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        try {
            CurrentUserInfoDTO currentUserInfoDTO = jwtTokenService.parseToken(
                    authorization.substring(AuthConstants.BEARER_PREFIX.length()));
            AuthContextHolder.setCurrentUser(currentUserInfoDTO);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            throw new AuthException(ResultCode.TOKEN_EXPIRED);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContextHolder.clear();
    }

    private boolean isWhitelisted(String requestUri) {
        return requestUri.startsWith(AuthConstants.AUTH_LOGIN_PATH)
                || requestUri.startsWith(AuthConstants.AUTH_REGISTER_PATH)
                || requestUri.startsWith(AuthConstants.HEALTH_CHECK_PATH)
                || requestUri.startsWith(AvatarConstants.DEFAULT_AVATAR_PATH)
                || requestUri.startsWith(UploadConstants.MEDIA_ACCESS_PATH);
    }

    private boolean isWhitelisted(HttpServletRequest request) {
        return isWhitelisted(request.getRequestURI())
                || (HttpMethod.GET.matches(request.getMethod()) && request.getRequestURI().startsWith("/api/posts"));
    }
}
