package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.vo.NotificationPageVO;
import cn.edu.scnu.platform.biz.model.vo.UnreadNotificationCountVO;

/**
 * 用户通知服务。
 *
 * @author Jesse Zen
 */
public interface UserNotificationService {

    /**
     * 查询通知列表。
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @return 通知分页
     */
    NotificationPageVO list(Integer page, Integer pageSize);

    /**
     * 查询未读通知数。
     *
     * @return 未读通知数
     */
    UnreadNotificationCountVO unreadCount();

    /**
     * 标记单条通知已读。
     *
     * @param id 通知主键
     */
    void markRead(Long id);

    /**
     * 标记全部通知已读。
     */
    void markAllRead();
}
