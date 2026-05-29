package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.dto.UserProfileUpdateDTO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;

/**
 * 用户资料服务。
 *
 * @author Jesse Zen
 */
public interface UserProfileService {

    /**
     * 查询指定用户资料。
     *
     * @param id 用户主键
     * @return 用户资料
     */
    UserInfoVO getUserProfile(Long id);

    /**
     * 更新当前用户资料。
     *
     * @param userProfileUpdateDTO 更新请求
     * @return 更新后的用户资料
     */
    UserInfoVO updateCurrentUserProfile(UserProfileUpdateDTO userProfileUpdateDTO);
}
