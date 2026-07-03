package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import org.apache.ibatis.annotations.Param;

/**
 * 用户账号数据访问接口。
 *
 * @author Jesse Zen
 */
public interface UserAccountDao {

    /**
     * 根据学号或工号查询用户。
     *
     * @param studentId 学号或工号
     * @return 用户账号
     */
    UserAccountDO findByStudentId(@Param("studentId") String studentId);

    /**
     * 根据主键查询用户。
     *
     * @param id 主键
     * @return 用户账号
     */
    UserAccountDO findById(@Param("id") Long id);

    /**
     * 新增用户账号。
     *
     * @param userAccountDO 用户账号
     * @return 影响行数
     */
    int insert(UserAccountDO userAccountDO);

    /**
     * 增加发帖数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int increasePostCount(@Param("id") Long id, @Param("updateTime") java.time.LocalDateTime updateTime);

    /**
     * 减少发帖数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int decreasePostCount(@Param("id") Long id, @Param("updateTime") java.time.LocalDateTime updateTime);

    /**
     * 增加评论数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int increaseCommentCount(@Param("id") Long id, @Param("updateTime") java.time.LocalDateTime updateTime);

    /**
     * 减少评论数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int decreaseCommentCount(@Param("id") Long id, @Param("updateTime") java.time.LocalDateTime updateTime);

    /**
     * 更新用户资料。
     *
     * @param id 主键
     * @param phone 手机号
     * @param avatar 头像
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updateProfile(@Param("id") Long id, @Param("name") String name,
            @Param("phone") String phone, @Param("avatar") String avatar,
            @Param("updateTime") java.time.LocalDateTime updateTime);
}
