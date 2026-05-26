package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.CommentActivityPublisher;
import cn.edu.scnu.platform.biz.manager.UserNotificationManager;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.event.CommentActivityEvent;
import cn.edu.scnu.platform.biz.model.event.CommentActivityTypeEnum;
import cn.edu.scnu.platform.biz.model.enums.NotificationTypeEnum;
import cn.edu.scnu.platform.common.constant.NotificationConstants;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 评论活动发布器实现。
 *
 * @author Jesse Zen
 */
@Component
public class NoopCommentActivityPublisher implements CommentActivityPublisher {

    private final UserNotificationManager userNotificationManager;
    private final PostDao postDao;
    private final UserAccountDao userAccountDao;

    public NoopCommentActivityPublisher(UserNotificationManager userNotificationManager, PostDao postDao,
            UserAccountDao userAccountDao) {
        this.userNotificationManager = userNotificationManager;
        this.postDao = postDao;
        this.userAccountDao = userAccountDao;
    }

    @Override
    public void publish(CommentActivityEvent commentActivityEvent) {
        Long recipientUserId = resolveRecipientUserId(commentActivityEvent);
        if (recipientUserId == null || recipientUserId.equals(commentActivityEvent.getActorUserId())) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        UserNotificationDO userNotificationDO = new UserNotificationDO();
        userNotificationDO.setRecipientUserId(recipientUserId);
        userNotificationDO.setActorUserId(commentActivityEvent.getActorUserId());
        userNotificationDO.setType(resolveType(commentActivityEvent).getCode());
        userNotificationDO.setTitle(resolveTitle(commentActivityEvent));
        userNotificationDO.setContent(resolveContent(commentActivityEvent));
        userNotificationDO.setPostId(commentActivityEvent.getPostId());
        userNotificationDO.setRead(NotificationConstants.DEFAULT_READ);
        userNotificationDO.setCreateTime(now);
        userNotificationDO.setUpdateTime(now);
        userNotificationManager.create(userNotificationDO);
    }

    private Long resolveRecipientUserId(CommentActivityEvent commentActivityEvent) {
        if (commentActivityEvent.getActivityType() == null) {
            return null;
        }
        return switch (commentActivityEvent.getActivityType()) {
            case COMMENT -> resolveCommentRecipientUserId(commentActivityEvent);
            case REPLY -> commentActivityEvent.getReplyToUserId();
        };
    }

    private Long resolveCommentRecipientUserId(CommentActivityEvent commentActivityEvent) {
        if (commentActivityEvent.getReplyToUserId() != null) {
            return commentActivityEvent.getReplyToUserId();
        }
        return findPostAuthorId(commentActivityEvent.getPostId());
    }

    private Long findPostAuthorId(Long postId) {
        PostDO postDO = postDao.findActiveById(postId);
        return postDO == null ? null : postDO.getAuthorId();
    }

    private NotificationTypeEnum resolveType(CommentActivityEvent commentActivityEvent) {
        if (commentActivityEvent.getActivityType() == CommentActivityTypeEnum.REPLY) {
            return NotificationTypeEnum.REPLY;
        }
        return NotificationTypeEnum.COMMENT;
    }

    private String resolveTitle(CommentActivityEvent commentActivityEvent) {
        if (commentActivityEvent.getActivityType() == CommentActivityTypeEnum.REPLY) {
            return NotificationConstants.REPLY_TITLE;
        }
        return NotificationConstants.COMMENT_TITLE;
    }

    private String resolveContent(CommentActivityEvent commentActivityEvent) {
        String actorName = findActorName(commentActivityEvent.getActorUserId());
        if (commentActivityEvent.getActivityType() == CommentActivityTypeEnum.REPLY) {
            return String.format(NotificationConstants.REPLY_CONTENT_TEMPLATE, actorName);
        }
        return String.format(NotificationConstants.COMMENT_CONTENT_TEMPLATE, actorName);
    }

    private String findActorName(Long actorUserId) {
        UserAccountDO userAccountDO = userAccountDao.findById(actorUserId);
        if (userAccountDO == null || !StringUtils.hasText(userAccountDO.getName())) {
            return NotificationConstants.SYSTEM_TITLE;
        }
        return userAccountDO.getName();
    }
}
