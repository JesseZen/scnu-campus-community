package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import org.springframework.stereotype.Component;

/**
 * 用户账号模型转换器。
 *
 * @author Jesse Zen
 */
@Component
public class UserAccountConvert {

    private final AvatarUrlBuilder avatarUrlBuilder;

    public UserAccountConvert(AvatarUrlBuilder avatarUrlBuilder) {
        this.avatarUrlBuilder = avatarUrlBuilder;
    }

    public UserInfoVO toUserInfoVO(UserAccountDO userAccountDO) {
        if (userAccountDO == null) {
            return null;
        }
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(userAccountDO.getId() == null ? null : String.valueOf(userAccountDO.getId()));
        userInfoVO.setStudentId(userAccountDO.getStudentId());
        userInfoVO.setName(userAccountDO.getName());
        userInfoVO.setPhone(userAccountDO.getPhone());
        userInfoVO.setIdentity(userAccountDO.getIdentity());
        userInfoVO.setAvatar(avatarUrlBuilder.resolveUserAvatar(userAccountDO));
        userInfoVO.setPostCount(userAccountDO.getPostCount());
        userInfoVO.setCommentCount(userAccountDO.getCommentCount());
        userInfoVO.setStatus(userAccountDO.getStatus());
        userInfoVO.setCreateTime(ApiDateTimeConverter.format(userAccountDO.getCreateTime()));
        return userInfoVO;
    }

    public CurrentUserInfoDTO toCurrentUserInfoDTO(UserAccountDO userAccountDO) {
        if (userAccountDO == null) {
            return null;
        }
        CurrentUserInfoDTO currentUserInfoDTO = new CurrentUserInfoDTO();
        currentUserInfoDTO.setId(userAccountDO.getId());
        currentUserInfoDTO.setStudentId(userAccountDO.getStudentId());
        currentUserInfoDTO.setName(userAccountDO.getName());
        currentUserInfoDTO.setPhone(userAccountDO.getPhone());
        currentUserInfoDTO.setIdentity(userAccountDO.getIdentity());
        return currentUserInfoDTO;
    }

    public UserInfoVO toPublicUserInfoVO(UserAccountDO userAccountDO) {
        UserInfoVO userInfoVO = toUserInfoVO(userAccountDO);
        if (userInfoVO == null) {
            return null;
        }
        userInfoVO.setStudentId(null);
        userInfoVO.setPhone(null);
        return userInfoVO;
    }
}
