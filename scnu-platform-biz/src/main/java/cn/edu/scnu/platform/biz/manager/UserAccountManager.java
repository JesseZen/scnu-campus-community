package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;

/**
 * 用户账号域管理器。
 *
 * @author Jesse Zen
 */
public interface UserAccountManager {

    /**
     * 根据学号或工号查询用户。
     *
     * @param studentId 学号或工号
     * @return 用户账号
     */
    UserAccountDO findByStudentId(String studentId);

    /**
     * 根据主键查询用户。
     *
     * @param id 主键
     * @return 用户账号
     */
    UserAccountDO findById(Long id);

    /**
     * 创建用户。
     *
     * @param userAccountDO 用户账号
     * @return 创建后的账号
     */
    UserAccountDO create(UserAccountDO userAccountDO);

    /**
     * 增加评论数。
     *
     * @param id 主键
     */
    void increaseCommentCount(Long id);

    /**
     * 减少评论数。
     *
     * @param id 主键
     */
    void decreaseCommentCount(Long id);

    /**
     * 更新用户资料。
     *
     * @param id 主键
     * @param phone 手机号
     * @param avatar 头像
     */
    void updateProfile(Long id, String name, String phone, String avatar);
}
