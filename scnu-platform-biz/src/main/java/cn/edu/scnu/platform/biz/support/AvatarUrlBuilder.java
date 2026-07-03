package cn.edu.scnu.platform.biz.support;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.common.constant.AvatarConstants;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 默认头像地址构造器。
 *
 * @author Jesse Zen
 */
@Component
public class AvatarUrlBuilder {

    public String resolveUserAvatar(UserAccountDO userAccountDO) {
        if (userAccountDO == null) {
            return buildDefaultAvatar(AvatarConstants.DEFAULT_USER_AVATAR_SEED, AvatarConstants.DEFAULT_USER_AVATAR_NAME);
        }
        return resolveUserAvatar(userAccountDO.getStudentId(), userAccountDO.getName(), userAccountDO.getAvatar());
    }

    public String resolveUserAvatar(String studentId, String name, String currentAvatar) {
        if (StringUtils.hasText(currentAvatar)) {
            return currentAvatar.trim();
        }
        return buildUserAvatar(studentId, name);
    }

    public String buildUserAvatar(String studentId, String name) {
        String seed = StringUtils.hasText(studentId)
                ? studentId.trim()
                : AvatarConstants.DEFAULT_USER_AVATAR_SEED;
        String displayName = StringUtils.hasText(name)
                ? name.trim()
                : AvatarConstants.DEFAULT_USER_AVATAR_NAME;
        return buildDefaultAvatar(seed, displayName);
    }

    public String buildDefaultAvatar(String seed, String name) {
        return AvatarConstants.DEFAULT_AVATAR_PATH + "?seed=" + seed + "&name=" + name;
    }
}
