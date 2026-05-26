package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.UserNotificationDao;
import cn.edu.scnu.platform.biz.manager.UserNotificationManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.query.NotificationQuery;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户通知域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class UserNotificationManagerImpl implements UserNotificationManager {

    private final UserNotificationDao userNotificationDao;

    public UserNotificationManagerImpl(UserNotificationDao userNotificationDao) {
        this.userNotificationDao = userNotificationDao;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserNotificationDO create(UserNotificationDO userNotificationDO) {
        userNotificationDao.insert(userNotificationDO);
        return userNotificationDO;
    }

    @Override
    public UserNotificationDO findById(Long id) {
        return userNotificationDao.findById(id);
    }

    @Override
    public List<UserNotificationDO> list(NotificationQuery notificationQuery) {
        return userNotificationDao.list(notificationQuery);
    }

    @Override
    public Long count(NotificationQuery notificationQuery) {
        return userNotificationDao.count(notificationQuery);
    }

    @Override
    public Long countUnread(Long recipientUserId) {
        return userNotificationDao.countUnreadByRecipientUserId(recipientUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long id) {
        userNotificationDao.markRead(id, LocalDateTime.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(Long recipientUserId) {
        userNotificationDao.markAllReadByRecipientUserId(recipientUserId, LocalDateTime.now());
    }
}
