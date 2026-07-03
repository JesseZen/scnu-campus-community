package cn.edu.scnu.platform;

import cn.edu.scnu.platform.biz.dao.CommentImageDao;
import cn.edu.scnu.platform.biz.dao.PostCommentDao;
import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.PostCommentManager;
import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CommentCreateDTO;
import cn.edu.scnu.platform.biz.model.enums.PostCategoryEnum;
import cn.edu.scnu.platform.biz.model.enums.PostStatusEnum;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import cn.edu.scnu.platform.common.constant.CommentConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockReset;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * 评论持久化集成测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(statements = {
        "DELETE FROM comment_image",
        "DELETE FROM post_comment",
        "DELETE FROM post_image",
        "DELETE FROM post",
        "DELETE FROM user_account"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class CommentPersistenceTests {

    @Autowired
    private UserAccountDao userAccountDao;

    @Autowired
    private PostDao postDao;

    @Autowired
    private PostCommentDao postCommentDao;

    @Autowired
    private CommentImageDao commentImageDao;

    @Autowired
    private PostCommentManager postCommentManager;

    @SpyBean(reset = MockReset.AFTER)
    private CommentImageDao spyCommentImageDao;

    @Test
    void createCommentShouldPersistImagesAndIncreaseCounters() {
        UserAccountDO author = createAuthor("2026003001", "Comment Author", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(author);
        PostDO postDO = createPost(author);
        postDao.insert(postDO);

        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 10, 0, 0);
        PostCommentDO commentDO = new PostCommentDO();
        commentDO.setPostId(postDO.getId());
        commentDO.setParentId(CommentConstants.ROOT_PARENT_ID);
        commentDO.setContent("First comment");
        commentDO.setAuthorId(author.getId());
        commentDO.setAuthorName(author.getName());
        commentDO.setAuthorAvatar(author.getAvatar());
        commentDO.setAnonymous(Boolean.FALSE);
        commentDO.setAnonymousName(CommentConstants.ANONYMOUS_NAME);
        commentDO.setAnonymousAvatar(CommentConstants.ANONYMOUS_AVATAR);
        commentDO.setStatus(CommentConstants.STATUS_ACTIVE);
        commentDO.setCreateTime(now);
        commentDO.setUpdateTime(now);
        int inserted = postCommentDao.insert(commentDO);

        CommentImageDO commentImageDO = new CommentImageDO();
        commentImageDO.setCommentId(commentDO.getId());
        commentImageDO.setUploaderId(author.getId());
        commentImageDO.setImageUrl("/api/uploads/comment/demo.png");
        commentImageDO.setSortOrder(0);
        commentImageDO.setCreateTime(now);
        int imageInserted = commentImageDao.insert(commentImageDO);

        postDao.increaseCommentCount(postDO.getId(), now);
        userAccountDao.increaseCommentCount(author.getId(), now);

        PostCommentDO savedComment = postCommentDao.findActiveById(commentDO.getId());
        List<CommentImageDO> savedImages = commentImageDao.listByCommentId(commentDO.getId());
        PostDO savedPost = postDao.findActiveById(postDO.getId());
        UserAccountDO savedAuthor = userAccountDao.findById(author.getId());

        assertEquals(1, inserted);
        assertEquals(1, imageInserted);
        assertNotNull(commentDO.getId());
        assertNotNull(savedComment);
        assertEquals("First comment", savedComment.getContent());
        assertEquals(1, savedImages.size());
        assertEquals(author.getId(), savedImages.get(0).getUploaderId());
        assertEquals("/api/uploads/comment/demo.png", savedImages.get(0).getImageUrl());
        assertEquals(1L, savedPost.getCommentCount());
        assertEquals(1L, savedAuthor.getCommentCount());
    }

    @Test
    void createCommentShouldRollbackWhenImageAssociationFails() {
        UserAccountDO author = createAuthor("2026003002", "Rollback Author", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(author);
        PostDO postDO = createPost(author);
        postDao.insert(postDO);
        doThrow(new RuntimeException("mock comment image failure")).when(spyCommentImageDao).insert(any());

        CommentCreateDTO commentCreateDTO = new CommentCreateDTO();
        commentCreateDTO.setContent("Rollback comment");
        commentCreateDTO.setAnonymous(Boolean.FALSE);

        assertThrows(RuntimeException.class, () -> postCommentManager.create(postDO, author, commentCreateDTO,
                List.of("http://localhost:8080/api/uploads/comment/demo.png"), author.getId()));

        Long total = postCommentDao.count(buildCommentQuery(postDO.getId()));
        PostDO savedPost = postDao.findActiveById(postDO.getId());
        UserAccountDO savedAuthor = userAccountDao.findById(author.getId());

        assertEquals(0L, total);
        assertEquals(0L, savedPost.getCommentCount());
        assertEquals(0L, savedAuthor.getCommentCount());
        assertNull(postCommentDao.findActiveById(1L));
    }

    @Test
    void deleteCommentShouldCascadeRepliesAndCleanupImages() {
        UserAccountDO author = createAuthor("2026003003", "Cascade Author", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(author);
        PostDO postDO = createPost(author);
        postDao.insert(postDO);

        CommentCreateDTO rootCreateDTO = new CommentCreateDTO();
        rootCreateDTO.setContent("Root comment");
        rootCreateDTO.setAnonymous(Boolean.FALSE);
        PostCommentDO rootComment = postCommentManager.create(postDO, author, rootCreateDTO,
                List.of("http://localhost:8080/api/uploads/comment/root.png"), author.getId());

        CommentCreateDTO replyCreateDTO = new CommentCreateDTO();
        replyCreateDTO.setContent("Reply comment");
        replyCreateDTO.setAnonymous(Boolean.FALSE);
        PostCommentDO replyComment = postCommentManager.reply(postDO, author, rootComment, replyCreateDTO,
                List.of(), author.getId());

        assertEquals(2L, postCommentDao.count(buildCommentQuery(postDO.getId())));
        assertEquals(1, commentImageDao.listByCommentId(rootComment.getId()).size());

        postCommentManager.delete(rootComment);

        assertEquals(CommentConstants.STATUS_DELETED, postCommentDao.findById(rootComment.getId()).getStatus());
        assertEquals(CommentConstants.STATUS_DELETED, postCommentDao.findById(replyComment.getId()).getStatus());
        assertEquals(0L, postCommentDao.count(buildCommentQuery(postDO.getId())));
        assertEquals(0, commentImageDao.listByCommentId(rootComment.getId()).size());
        assertEquals(0L, postDao.findActiveById(postDO.getId()).getCommentCount());
        assertEquals(0L, userAccountDao.findById(author.getId()).getCommentCount());
    }

    private cn.edu.scnu.platform.biz.model.query.CommentQuery buildCommentQuery(Long postId) {
        cn.edu.scnu.platform.biz.model.query.CommentQuery commentQuery =
                new cn.edu.scnu.platform.biz.model.query.CommentQuery();
        commentQuery.setPostId(postId);
        commentQuery.setStatus(CommentConstants.STATUS_ACTIVE);
        commentQuery.setPage(1);
        commentQuery.setPageSize(10);
        commentQuery.setOffset(0);
        return commentQuery;
    }

    private UserAccountDO createAuthor(String studentId, String name, String identity) {
        UserAccountDO userAccountDO = new UserAccountDO();
        userAccountDO.setStudentId(studentId);
        userAccountDO.setName(name);
        userAccountDO.setPhone("13800138011");
        userAccountDO.setIdentity(identity);
        userAccountDO.setPasswordHash("hashed-password");
        userAccountDO.setAvatar("/avatar-comment.png");
        userAccountDO.setPostCount(0L);
        userAccountDO.setCommentCount(0L);
        userAccountDO.setStatus("enabled");
        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 9, 0, 0);
        userAccountDO.setCreateTime(now);
        userAccountDO.setUpdateTime(now);
        return userAccountDO;
    }

    private PostDO createPost(UserAccountDO author) {
        PostDO postDO = new PostDO();
        postDO.setTitle("Comment target");
        postDO.setContent("Comment target content");
        postDO.setCategory(PostCategoryEnum.SOCIAL.getCode());
        postDO.setAuthorId(author.getId());
        postDO.setAuthorName(author.getName());
        postDO.setAuthorAvatar(author.getAvatar());
        postDO.setAnonymous(Boolean.FALSE);
        postDO.setAnonymousName("匿名用户");
        postDO.setAnonymousAvatar("");
        postDO.setTop(Boolean.FALSE);
        postDO.setEssence(Boolean.FALSE);
        postDO.setStatus(PostStatusEnum.ACTIVE.getCode());
        postDO.setCommentCount(0L);
        LocalDateTime now = LocalDateTime.of(2026, 6, 18, 9, 30, 0);
        postDO.setCreateTime(now);
        postDO.setUpdateTime(now);
        return postDO;
    }
}
