package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.query.NotificationQuery;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户通知数据访问接口。
 *
 * @author Jesse Zen
 */
public interface UserNotificationDao {

    /**
     * 新增通知。
     *
     * @param userNotificationDO 通知
     * @return 影响行数
     */
    int insert(UserNotificationDO userNotificationDO);

    /**
     * 根据主键查询通知。
     *
     * @param id 主键
     * @return 通知
     */
    UserNotificationDO findById(@Param("id") Long id);

    /**
     * 查询通知列表。
     *
     * @param notificationQuery 查询条件
     * @return 通知列表
     */
    List<UserNotificationDO> list(NotificationQuery notificationQuery);

    /**
     * 统计通知总数。
     *
     * @param notificationQuery 查询条件
     * @return 总数
     */
    Long count(NotificationQuery notificationQuery);

    /**
     * 统计未读通知数。
     *
     * @param recipientUserId 接收者主键
     * @return 未读数
     */
    Long countUnreadByRecipientUserId(@Param("recipientUserId") Long recipientUserId);

    /**
     * 标记单条通知为已读。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int markRead(@Param("id") Long id, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 标记用户全部通知为已读。
     *
     * @param recipientUserId 接收者主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int markAllReadByRecipientUserId(@Param("recipientUserId") Long recipientUserId,
            @Param("updateTime") LocalDateTime updateTime);
}
