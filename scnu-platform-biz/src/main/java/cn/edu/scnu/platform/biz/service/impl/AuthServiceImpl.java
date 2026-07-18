package cn.edu.scnu.platform.biz.service.impl;

import java.time.LocalDateTime;

import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.manager.AuthManager;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.AuthLoginDTO;
import cn.edu.scnu.platform.biz.model.dto.AuthRegisterDTO;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import cn.edu.scnu.platform.biz.model.vo.AuthTokenVO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;
import cn.edu.scnu.platform.biz.service.AuthService;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.constant.UserAccountConstants;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserAccountManager userAccountManager;
    private final AuthManager authManager;
    private final UserAccountConvert userAccountConvert;
    private final AvatarUrlBuilder avatarUrlBuilder;

    public AuthServiceImpl(UserAccountManager userAccountManager, AuthManager authManager,
            UserAccountConvert userAccountConvert, AvatarUrlBuilder avatarUrlBuilder) {
        this.userAccountManager = userAccountManager;
        this.authManager = authManager;
        this.userAccountConvert = userAccountConvert;
        this.avatarUrlBuilder = avatarUrlBuilder;
    }

    @Override
    public AuthTokenVO register(AuthRegisterDTO authRegisterDTO) {
        UserAccountDO existUserAccountDO = userAccountManager.findByStudentId(authRegisterDTO.getStudentId());
        if (existUserAccountDO != null) {
            throw new BusinessException(ResultCode.DUPLICATE_ACCOUNT);
        }
        UserAccountDO userAccountDO = new UserAccountDO();
        userAccountDO.setStudentId(authRegisterDTO.getStudentId());
        userAccountDO.setName(authRegisterDTO.getName());
        userAccountDO.setPhone(authRegisterDTO.getPhone());
        // Public registration can only create student accounts. Teacher accounts are provisioned separately.
        userAccountDO.setIdentity(UserIdentityEnum.STUDENT.getCode());
        userAccountDO.setPasswordHash(authManager.encodePassword(authRegisterDTO.getPassword()));
        userAccountDO.setAvatar(avatarUrlBuilder.buildUserAvatar(
                authRegisterDTO.getStudentId(),
                authRegisterDTO.getName()));
        userAccountDO.setPostCount(UserAccountConstants.DEFAULT_POST_COUNT);
        userAccountDO.setCommentCount(UserAccountConstants.DEFAULT_COMMENT_COUNT);
        userAccountDO.setStatus(UserAccountConstants.STATUS_ACTIVE);
        userAccountDO.setCreateTime(LocalDateTime.now());
        userAccountDO.setUpdateTime(LocalDateTime.now());
        UserAccountDO createdUserAccountDO = userAccountManager.create(userAccountDO);
        return buildAuthTokenVO(createdUserAccountDO);
    }

    @Override
    public AuthTokenVO login(AuthLoginDTO authLoginDTO) {
        UserAccountDO userAccountDO = userAccountManager.findByStudentId(authLoginDTO.getUsername());
        if (userAccountDO == null) {
            throw new AuthException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        if (!authManager.matchesPassword(authLoginDTO.getPassword(), userAccountDO.getPasswordHash())) {
            throw new AuthException(ResultCode.PASSWORD_INCORRECT);
        }
        return buildAuthTokenVO(userAccountDO);
    }

    @Override
    public void logout() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
    }

    @Override
    public UserInfoVO getCurrentUser() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        UserAccountDO userAccountDO = userAccountManager.findById(currentUserInfoDTO.getId());
        if (userAccountDO == null) {
            throw new AuthException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        return userAccountConvert.toUserInfoVO(userAccountDO);
    }

    private AuthTokenVO buildAuthTokenVO(UserAccountDO userAccountDO) {
        AuthTokenVO authTokenVO = new AuthTokenVO();
        authTokenVO.setToken(authManager.generateToken(userAccountDO));
        authTokenVO.setUserInfo(userAccountConvert.toUserInfoVO(userAccountDO));
        return authTokenVO;
    }
}
