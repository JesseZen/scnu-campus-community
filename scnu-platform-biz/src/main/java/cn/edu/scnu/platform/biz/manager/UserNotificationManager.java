package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.query.NotificationQuery;

import java.util.List;

/**
 * 用户通知域管理器。
 *
 * @author Jesse Zen
 */
public interface UserNotificationManager {

    /**
     * 创建通知。
     *
     * @param userNotificationDO 通知
     * @return 创建后的通知
     */
    UserNotificationDO create(UserNotificationDO userNotificationDO);

    /**
     * 根据主键查询通知。
     *
     * @param id 主键
     * @return 通知
     */
    UserNotificationDO findById(Long id);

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
     * 统计未读数。
     *
     * @param recipientUserId 接收者主键
     * @return 未读数
     */
    Long countUnread(Long recipientUserId);

    /**
     * 标记单条通知已读。
     *
     * @param id 主键
     */
    void markRead(Long id);

    /**
     * 标记全部通知已读。
     *
     * @param recipientUserId 接收者主键
     */
    void markAllRead(Long recipientUserId);
}
