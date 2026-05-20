package cn.edu.scnu.platform;

import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.PostImageDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.enums.PostCategoryEnum;
import cn.edu.scnu.platform.biz.model.enums.PostStatusEnum;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 帖子持久化集成测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(statements = {
        "DELETE FROM post_image",
        "DELETE FROM post",
        "DELETE FROM user_account"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PostPersistenceTests {

    @Autowired
    private UserAccountDao userAccountDao;

    @Autowired
    private PostDao postDao;

    @Autowired
    private PostImageDao postImageDao;

    @Test
    void insertAndLoadPostShouldWork() {
        UserAccountDO author = createAuthor("2026002001", "Post Author", UserIdentityEnum.STUDENT.getCode());
        userAccountDao.insert(author);
        LocalDateTime now = LocalDateTime.of(2026, 6, 17, 11, 0, 0);
        PostDO postDO = new PostDO();
        postDO.setTitle("Test post");
        postDO.setContent("Test content");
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
        postDO.setCreateTime(now);
        postDO.setUpdateTime(now);

        int inserted = postDao.insert(postDO);
        PostImageDO postImageDO = new PostImageDO();
        postImageDO.setPostId(postDO.getId());
        postImageDO.setImageUrl("/media/images/test.png");
        postImageDO.setSortOrder(0);
        postImageDO.setCreateTime(now);
        int imageInserted = postImageDao.insert(postImageDO);

        PostDO saved = postDao.findActiveById(postDO.getId());
        List<PostImageDO> images = postImageDao.listByPostId(postDO.getId());

        assertEquals(1, inserted);
        assertEquals(1, imageInserted);
        assertNotNull(postDO.getId());
        assertNotNull(saved);
        assertEquals("Test post", saved.getTitle());
        assertEquals(author.getId(), saved.getAuthorId());
        assertEquals(Boolean.FALSE, saved.getTop());
        assertEquals(1, images.size());
        assertEquals("/media/images/test.png", images.get(0).getImageUrl());
    }

    private UserAccountDO createAuthor(String studentId, String name, String identity) {
        UserAccountDO userAccountDO = new UserAccountDO();
        userAccountDO.setStudentId(studentId);
        userAccountDO.setName(name);
        userAccountDO.setPhone("13800138001");
        userAccountDO.setIdentity(identity);
        userAccountDO.setPasswordHash("hashed-password");
        userAccountDO.setAvatar("/avatar.png");
        userAccountDO.setPostCount(0L);
        userAccountDO.setCommentCount(0L);
        userAccountDO.setStatus("enabled");
        LocalDateTime now = LocalDateTime.of(2026, 6, 17, 10, 0, 0);
        userAccountDO.setCreateTime(now);
        userAccountDO.setUpdateTime(now);
        return userAccountDO;
    }
}
