package cn.edu.scnu.platform;

import cn.edu.scnu.platform.biz.dao.PostCommentDao;
import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.CommentActivityPublisher;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.event.CommentActivityEvent;
import cn.edu.scnu.platform.biz.model.event.CommentActivityTypeEnum;
import cn.edu.scnu.platform.biz.model.enums.PostCategoryEnum;
import cn.edu.scnu.platform.biz.model.enums.PostStatusEnum;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import cn.edu.scnu.platform.common.constant.CommentConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 通知持久化集成测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(statements = {
        "DELETE FROM user_notification",
        "DELETE FROM comment_image",
        "DELETE FROM post_comment",
        "DELETE FROM post_image",
        "DELETE FROM post",
        "DELETE FROM user_account"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class NotificationPersistenceTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserAccountDao userAccountDao;

    @Autowired
    private PostDao postDao;

    @Autowired
    private PostCommentDao postCommentDao;

    @Autowired
    private CommentActivityPublisher commentActivityPublisher;

    @Test
    void publishCommentActivityShouldPersistRecipientNotification() {
        UserAccountDO postAuthor = createUser("2026004001", "帖子作者", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(postAuthor);
        UserAccountDO commentAuthor = createUser("2026004002", "评论用户", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(commentAuthor);
        PostDO postDO = createPost(postAuthor);
        postDao.insert(postDO);

        CommentActivityEvent commentActivityEvent = new CommentActivityEvent();
        commentActivityEvent.setActorUserId(commentAuthor.getId());
        commentActivityEvent.setPostId(postDO.getId());
        commentActivityEvent.setCommentId(1001L);
        commentActivityEvent.setActivityType(CommentActivityTypeEnum.COMMENT);

        commentActivityPublisher.publish(commentActivityEvent);

        Long notificationCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_notification WHERE recipient_user_id = ?",
                Long.class,
                postAuthor.getId());

        assertEquals(1L, notificationCount);
    }

    @Test
    void publishReplyActivityShouldSuppressSelfNotification() {
        UserAccountDO userAccountDO = createUser("2026004003", "同一用户", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(userAccountDO);
        PostDO postDO = createPost(userAccountDO);
        postDao.insert(postDO);
        PostCommentDO postCommentDO = createComment(postDO, userAccountDO);
        postCommentDao.insert(postCommentDO);

        CommentActivityEvent commentActivityEvent = new CommentActivityEvent();
        commentActivityEvent.setActorUserId(userAccountDO.getId());
        commentActivityEvent.setPostId(postDO.getId());
        commentActivityEvent.setCommentId(postCommentDO.getId());
        commentActivityEvent.setActivityType(CommentActivityTypeEnum.REPLY);
        commentActivityEvent.setReplyToUserId(userAccountDO.getId());
        commentActivityEvent.setReplyToName(userAccountDO.getName());

        commentActivityPublisher.publish(commentActivityEvent);

        Long notificationCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user_notification", Long.class);

        assertEquals(0L, notificationCount);
    }

    private UserAccountDO createUser(String studentId, String name, String identity) {
        UserAccountDO userAccountDO = new UserAccountDO();
        userAccountDO.setStudentId(studentId);
        userAccountDO.setName(name);
        userAccountDO.setPhone("13800138012");
        userAccountDO.setIdentity(identity);
        userAccountDO.setPasswordHash("hashed-password");
        userAccountDO.setAvatar("/avatar-notification.png");
        userAccountDO.setPostCount(0L);
        userAccountDO.setCommentCount(0L);
        userAccountDO.setStatus("enabled");
        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 11, 0, 0);
        userAccountDO.setCreateTime(now);
        userAccountDO.setUpdateTime(now);
        return userAccountDO;
    }

    private PostDO createPost(UserAccountDO author) {
        PostDO postDO = new PostDO();
        postDO.setTitle("Notification target");
        postDO.setContent("Notification target content");
        postDO.setCategory(PostCategoryEnum.SOCIAL.getCode());
        postDO.setAuthorId(author.getId());
        postDO.setAuthorName(author.getName());
        postDO.setAuthorAvatar(author.getAvatar());
        postDO.setAnonymous(Boolean.FALSE);
        postDO.setAnonymousName(CommentConstants.ANONYMOUS_NAME);
        postDO.setAnonymousAvatar(CommentConstants.ANONYMOUS_AVATAR);
        postDO.setTop(Boolean.FALSE);
        postDO.setEssence(Boolean.FALSE);
        postDO.setStatus(PostStatusEnum.ACTIVE.getCode());
        postDO.setCommentCount(0L);
        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 11, 30, 0);
        postDO.setCreateTime(now);
        postDO.setUpdateTime(now);
        return postDO;
    }

    private PostCommentDO createComment(PostDO postDO, UserAccountDO author) {
        PostCommentDO postCommentDO = new PostCommentDO();
        postCommentDO.setPostId(postDO.getId());
        postCommentDO.setParentId(CommentConstants.ROOT_PARENT_ID);
        postCommentDO.setReplyToUserId(null);
        postCommentDO.setReplyToName(null);
        postCommentDO.setContent("Original comment");
        postCommentDO.setAuthorId(author.getId());
        postCommentDO.setAuthorName(author.getName());
        postCommentDO.setAuthorAvatar(author.getAvatar());
        postCommentDO.setAnonymous(Boolean.FALSE);
        postCommentDO.setAnonymousName(CommentConstants.ANONYMOUS_NAME);
        postCommentDO.setAnonymousAvatar(CommentConstants.ANONYMOUS_AVATAR);
        postCommentDO.setStatus(CommentConstants.STATUS_ACTIVE);
        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 11, 40, 0);
        postCommentDO.setCreateTime(now);
        postCommentDO.setUpdateTime(now);
        return postCommentDO;
    }
}
