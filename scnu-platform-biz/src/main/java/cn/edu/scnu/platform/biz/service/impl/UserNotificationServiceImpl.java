package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.convert.NotificationConvert;
import cn.edu.scnu.platform.biz.manager.UserNotificationManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.query.NotificationQuery;
import cn.edu.scnu.platform.biz.model.vo.NotificationPageVO;
import cn.edu.scnu.platform.biz.model.vo.NotificationVO;
import cn.edu.scnu.platform.biz.model.vo.UnreadNotificationCountVO;
import cn.edu.scnu.platform.biz.service.UserNotificationService;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.constant.NotificationConstants;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户通知服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class UserNotificationServiceImpl implements UserNotificationService {

    private final UserNotificationManager userNotificationManager;
    private final NotificationConvert notificationConvert;

    public UserNotificationServiceImpl(UserNotificationManager userNotificationManager,
            NotificationConvert notificationConvert) {
        this.userNotificationManager = userNotificationManager;
        this.notificationConvert = notificationConvert;
    }

    @Override
    public NotificationPageVO list(Integer page, Integer pageSize) {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        NotificationQuery notificationQuery = buildPageQuery(currentUserInfoDTO.getId(), page, pageSize);
        List<NotificationVO> records = userNotificationManager.list(notificationQuery).stream()
                .map(notificationConvert::toNotificationVO)
                .toList();
        NotificationPageVO notificationPageVO = new NotificationPageVO();
        notificationPageVO.setRecords(records);
        notificationPageVO.setTotal(userNotificationManager.count(notificationQuery));
        notificationPageVO.setPage(notificationQuery.getPage());
        notificationPageVO.setPageSize(notificationQuery.getPageSize());
        return notificationPageVO;
    }

    @Override
    public UnreadNotificationCountVO unreadCount() {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UnreadNotificationCountVO unreadNotificationCountVO = new UnreadNotificationCountVO();
        unreadNotificationCountVO.setCount(userNotificationManager.countUnread(currentUserInfoDTO.getId()));
        return unreadNotificationCountVO;
    }

    @Override
    public void markRead(Long id) {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserNotificationDO userNotificationDO = requireOwnedNotification(currentUserInfoDTO.getId(), id);
        userNotificationManager.markRead(userNotificationDO.getId());
    }

    @Override
    public void markAllRead() {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        userNotificationManager.markAllRead(currentUserInfoDTO.getId());
    }

    private NotificationQuery buildPageQuery(Long recipientUserId, Integer page, Integer pageSize) {
        int safePage = page == null || page < 1 ? NotificationConstants.DEFAULT_PAGE : page;
        int safePageSize = pageSize == null || pageSize < 1 ? NotificationConstants.DEFAULT_PAGE_SIZE : pageSize;
        safePageSize = Math.min(safePageSize, NotificationConstants.MAX_PAGE_SIZE);
        NotificationQuery notificationQuery = new NotificationQuery();
        notificationQuery.setRecipientUserId(recipientUserId);
        notificationQuery.setPage(safePage);
        notificationQuery.setPageSize(safePageSize);
        notificationQuery.setOffset((safePage - 1) * safePageSize);
        return notificationQuery;
    }

    private UserNotificationDO requireOwnedNotification(Long recipientUserId, Long notificationId) {
        UserNotificationDO userNotificationDO = userNotificationManager.findById(notificationId);
        if (userNotificationDO == null) {
            throw new BusinessException(ResultCode.NOTIFICATION_NOT_FOUND);
        }
        if (!recipientUserId.equals(userNotificationDO.getRecipientUserId())) {
            throw new BusinessException(ResultCode.NOTIFICATION_FORBIDDEN);
        }
        return userNotificationDO;
    }

    private CurrentUserInfoDTO requireCurrentUser() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        return currentUserInfoDTO;
    }
}
