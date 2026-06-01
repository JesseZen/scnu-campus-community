package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.dto.AuthLoginDTO;
import cn.edu.scnu.platform.biz.model.dto.AuthRegisterDTO;
import cn.edu.scnu.platform.biz.model.vo.AuthTokenVO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;

/**
 * 认证服务。
 *
 * @author Jesse Zen
 */
public interface AuthService {

    /**
     * 用户注册。
     *
     * @param authRegisterDTO 注册请求
     * @return 登录令牌
     */
    AuthTokenVO register(AuthRegisterDTO authRegisterDTO);

    /**
     * 用户登录。
     *
     * @param authLoginDTO 登录请求
     * @return 登录令牌
     */
    AuthTokenVO login(AuthLoginDTO authLoginDTO);

    /**
     * 用户登出。
     */
    void logout();

    /**
     * 获取当前登录用户。
     *
     * @return 当前用户信息
     */
    UserInfoVO getCurrentUser();
}
