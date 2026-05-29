package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.dto.UserProfileUpdateDTO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;
import cn.edu.scnu.platform.biz.service.UserProfileService;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Service;

/**
 * 用户资料服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserAccountManager userAccountManager;
    private final UserAccountConvert userAccountConvert;

    public UserProfileServiceImpl(UserAccountManager userAccountManager, UserAccountConvert userAccountConvert) {
        this.userAccountManager = userAccountManager;
        this.userAccountConvert = userAccountConvert;
    }

    @Override
    public UserInfoVO getUserProfile(Long id) {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserAccountDO targetUserAccountDO = requireTargetUser(id);
        if (id.equals(currentUserInfoDTO.getId())) {
            return userAccountConvert.toUserInfoVO(targetUserAccountDO);
        }
        return userAccountConvert.toPublicUserInfoVO(targetUserAccountDO);
    }

    @Override
    public UserInfoVO updateCurrentUserProfile(UserProfileUpdateDTO userProfileUpdateDTO) {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserAccountDO currentUserAccountDO = requireCurrentAccount(currentUserInfoDTO.getId());
        String phone = userProfileUpdateDTO.getPhone() == null
                ? currentUserAccountDO.getPhone() : userProfileUpdateDTO.getPhone();
        String avatar = userProfileUpdateDTO.getAvatar() == null
                ? currentUserAccountDO.getAvatar() : userProfileUpdateDTO.getAvatar();
        userAccountManager.updateProfile(currentUserInfoDTO.getId(), phone, avatar);
        return userAccountConvert.toUserInfoVO(requireCurrentAccount(currentUserInfoDTO.getId()));
    }

    private CurrentUserInfoDTO requireCurrentUser() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        return currentUserInfoDTO;
    }

    private UserAccountDO requireCurrentAccount(Long id) {
        UserAccountDO userAccountDO = userAccountManager.findById(id);
        if (userAccountDO == null) {
            throw new AuthException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        return userAccountDO;
    }

    private UserAccountDO requireTargetUser(Long id) {
        UserAccountDO userAccountDO = userAccountManager.findById(id);
        if (userAccountDO == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return userAccountDO;
    }
}
