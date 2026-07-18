package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.config.AuthInterceptor;
import cn.edu.scnu.platform.biz.config.TraceIdInterceptor;
import cn.edu.scnu.platform.biz.config.WebMvcConfig;
import cn.edu.scnu.platform.biz.convert.CommentConvert;
import cn.edu.scnu.platform.biz.convert.PostConvert;
import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.dao.CommentImageDao;
import cn.edu.scnu.platform.biz.handler.GlobalExceptionHandler;
import cn.edu.scnu.platform.biz.manager.CommentActivityPublisher;
import cn.edu.scnu.platform.biz.manager.impl.AuthManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.NoopCommentActivityPublisher;
import cn.edu.scnu.platform.biz.manager.impl.PostCommentManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.PostManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.SystemManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UploadManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UserAccountManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UserNotificationManagerImpl;
import cn.edu.scnu.platform.biz.service.impl.AuthServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.HealthCheckServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.PostCommentServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.PostServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.UserProfileServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.UploadServiceImpl;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
import cn.edu.scnu.platform.common.config.properties.UploadProperties;
import cn.edu.scnu.platform.infra.config.MybatisConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockReset;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 评论控制器测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest(
        classes = PostCommentControllerTests.TestConfiguration.class,
        properties = {
                "spring.profiles.active=test",
                "spring.datasource.url=jdbc:h2:mem:scnu_platform;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.flyway.enabled=true",
                "spring.flyway.locations=classpath:db/migration",
                "spring.sql.init.mode=never",
                "mybatis.mapper-locations=classpath*:mapper/**/*.xml",
                "mybatis.type-aliases-package=cn.edu.scnu.platform.biz.model.dataobject",
                "scnu.jwt.secret=change-this-in-real-env-change-this-secret",
                "scnu.jwt.issuer=scnu-platform-test",
                "scnu.jwt.expiration-minutes=120",
                "scnu.upload.public-base-url=http://localhost:8080",
                "scnu.upload.storage-mode=local",
                "scnu.upload.max-file-size=5242880",
                "scnu.upload.local-directory=${java.io.tmpdir}/scnu-platform-test/comments",
                "spring.data.redis.host=localhost",
                "spring.data.redis.port=6379"
        }
)
@AutoConfigureMockMvc
@Sql(statements = {
        "DELETE FROM user_notification",
        "DELETE FROM comment_image",
        "DELETE FROM post_comment",
        "DELETE FROM post_image",
        "DELETE FROM post",
        "DELETE FROM upload_file",
        "DELETE FROM user_account"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PostCommentControllerTests {

    private static final Path UPLOAD_ROOT = Path.of(System.getProperty("java.io.tmpdir"),
            "scnu-platform-test", "comments");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean(reset = MockReset.AFTER)
    private CommentActivityPublisher commentActivityPublisher;

    @SpyBean(reset = MockReset.AFTER)
    private CommentImageDao commentImageDao;

    @BeforeEach
    void setUp() throws Exception {
        deleteUploadRoot();
    }

    @AfterEach
    void tearDown() throws Exception {
        deleteUploadRoot();
    }

    @Test
    void publishCommentShouldReturnCommentPayloadAndIncrementCounters() throws Exception {
        String token = registerAndExtractToken("2021003001", "评论作者", "student");
        String postId = publishPostAndExtractId(token, "Comment post", "Comment target content", false);

        mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .file(new MockMultipartFile("images", "demo.png", "image/png", pngBytes()))
                        .param("content", "First comment")
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").isString())
                .andExpect(jsonPath("$.data.content").value("First comment"))
                .andExpect(jsonPath("$.data.images[0]").exists())
                .andExpect(jsonPath("$.data.authorName").value("评论作者"))
                .andExpect(jsonPath("$.data.parentId").value("0"));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.commentCount").value(1));

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.commentCount").value(1));
    }

    @Test
    void listReplyDeleteAndAnonymousShouldMatchContract() throws Exception {
        String authorToken = registerAndExtractToken("2021003002", "真实评论者", "student");
        String otherToken = registerAndExtractToken("2021003003", "其他用户", "student");
        String teacherToken = registerAndExtractToken("2021003004", "教师用户", "teacher");
        String postId = publishPostAndExtractId(authorToken, "Reply post", "Reply content target", false);

        String commentId = publishCommentAndExtractId(authorToken, postId, "Root comment", true);
        String replyId = replyCommentAndExtractId(otherToken, postId, commentId, "Reply comment", false);

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.records", hasSize(2)))
                .andExpect(jsonPath("$.data.records[0].id").value(commentId))
                .andExpect(jsonPath("$.data.records[0].authorName").value("匿名用户"))
                .andExpect(jsonPath("$.data.records[0].authorAvatar").value("/api/default-avatar?seed=anonymous&name=匿"))
                .andExpect(jsonPath("$.data.records[0].anonymous").value(true))
                .andExpect(jsonPath("$.data.records[1].id").value(replyId))
                .andExpect(jsonPath("$.data.records[1].parentId").value(commentId))
                .andExpect(jsonPath("$.data.records[1].replyToName").value("匿名用户"))
                .andExpect(jsonPath("$.data.records[1].createTime").value(org.hamcrest.Matchers.containsString("T")));

        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("A0305"));

        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").doesNotExist());

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records", hasSize(0)));
    }

    @Test
    void publishShouldRejectMissingTokenTooManyImagesAndMissingPost() throws Exception {
        String token = registerAndExtractToken("2021003005", "校验用户", "student");
        String postId = publishPostAndExtractId(token, "Validate post", "Validate post content", false);

        mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .file(new MockMultipartFile("images", "demo.png", "image/png", pngBytes()))
                        .param("content", "No auth")
                        .param("anonymous", "false"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));

        mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .file(new MockMultipartFile("images", "1.png", "image/png", pngBytes()))
                        .file(new MockMultipartFile("images", "2.png", "image/png", pngBytes()))
                        .file(new MockMultipartFile("images", "3.png", "image/png", pngBytes()))
                        .file(new MockMultipartFile("images", "4.png", "image/png", pngBytes()))
                        .param("content", "Too many images")
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0425"));

        mockMvc.perform(multipart("/api/posts/{postId}/comments", 999999L)
                        .param("content", "Missing post")
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("A0405"));
    }

    @Test
    void publishShouldRejectBlankContent() throws Exception {
        String token = registerAndExtractToken("2021003008", "空白用户", "student");
        String postId = publishPostAndExtractId(token, "Blank post", "Blank target content", false);

        mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .param("content", "   ")
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0424"));
    }

    @Test
    void replyShouldRejectOverlongContent() throws Exception {
        String token = registerAndExtractToken("2021003009", "超长用户", "student");
        String postId = publishPostAndExtractId(token, "Long reply post", "Long reply target content", false);
        String commentId = publishCommentAndExtractId(token, postId, "Root for long reply", false);

        mockMvc.perform(multipart("/api/posts/{postId}/comments/{commentId}/reply", postId, commentId)
                        .param("content", "评".repeat(501))
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0424"));
    }

    @Test
    void publishAndReplyShouldInvokeNotificationSeam() throws Exception {
        String token = registerAndExtractToken("2021003006", "通知用户", "student");
        String postId = publishPostAndExtractId(token, "Notify post", "Notify content", false);
        String commentId = publishCommentAndExtractId(token, postId, "Notify comment", false);

        replyCommentAndExtractId(token, postId, commentId, "Notify reply", false);

        ArgumentCaptor<cn.edu.scnu.platform.biz.model.event.CommentActivityEvent> captor =
                ArgumentCaptor.forClass(cn.edu.scnu.platform.biz.model.event.CommentActivityEvent.class);
        verify(commentActivityPublisher, atLeastOnce()).publish(captor.capture());
        assertEquals(2, captor.getAllValues().size());
        verify(commentActivityPublisher, atLeastOnce()).publish(any());
    }

    @Test
    void publishShouldCleanupStoredFilesWhenCommentPersistenceFails() throws Exception {
        String token = registerAndExtractToken("2021003007", "清理用户", "student");
        String postId = publishPostAndExtractId(token, "Cleanup post", "Cleanup target content", false);
        doThrow(new RuntimeException("mock comment image failure")).when(commentImageDao).insert(any());

        mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .file(new MockMultipartFile("images", "demo.png", "image/png", pngBytes()))
                        .param("content", "Cleanup comment")
                        .param("anonymous", "false")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("B0001"));

        long fileCount = countStoredFiles();
        if (fileCount != 0L) {
            throw new AssertionError("Expected stored files to be cleaned up, actual count: " + fileCount);
        }
    }

    @Test
    void deleteShouldCleanupCommentImagesAndStoredFiles() throws Exception {
        String token = registerAndExtractToken("2021003010", "删除图片用户", "student");
        String teacherToken = registerAndExtractToken("2021003011", "删除教师", "teacher");
        String postId = publishPostAndExtractId(token, "Delete image post", "Delete image target content", false);
        String commentId = publishCommentAndExtractIdWithImage(token, postId, "Delete image comment", false);
        String replyId = replyCommentAndExtractId(token, postId, commentId, "Delete child reply", false);

        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records", hasSize(0)));

        assertEquals(0, commentImageDao.listByCommentId(Long.valueOf(commentId)).size());
        assertEquals(0, commentImageDao.listByCommentId(Long.valueOf(replyId)).size());
        long fileCount = countStoredFiles();
        if (fileCount != 0L) {
            throw new AssertionError("Expected comment images to be cleaned up after delete, actual count: " + fileCount);
        }
    }

    private String registerAndExtractToken(String studentId, String name, String identity) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":"%s",
                                  "name":"%s",
                                  "phone":"13800138000",
                                  "identity":"%s",
                                  "password":"123456"
                                }
                                """.formatted(studentId, name, identity)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        if ("teacher".equals(identity)) {
            jdbcTemplate.update("UPDATE user_account SET identity = ? WHERE student_id = ?", "teacher", studentId);
            response = mockMvc.perform(post("/api/auth/login")
                            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "username":"%s",
                                      "password":"123456"
                                    }
                                    """.formatted(studentId)))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
        }
        return extractField(response, "token");
    }

    private String publishPostAndExtractId(String token, String title, String content, Boolean anonymous)
            throws Exception {
        String response = mockMvc.perform(post("/api/posts")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"%s",
                                  "content":"%s",
                                  "category":"social",
                                  "anonymous":%s,
                                  "images":[]
                                }
                                """.formatted(title, content, anonymous))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractField(response, "id");
    }

    private String publishCommentAndExtractId(String token, String postId, String content, Boolean anonymous)
            throws Exception {
        String response = mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .param("content", content)
                        .param("anonymous", String.valueOf(anonymous))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractField(response, "id");
    }

    private String publishCommentAndExtractIdWithImage(String token, String postId, String content, Boolean anonymous)
            throws Exception {
        String response = mockMvc.perform(multipart("/api/posts/{postId}/comments", postId)
                        .file(new MockMultipartFile("images", "demo.png", "image/png", pngBytes()))
                        .param("content", content)
                        .param("anonymous", String.valueOf(anonymous))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractField(response, "id");
    }

    private String replyCommentAndExtractId(String token, String postId, String commentId, String content,
            Boolean anonymous) throws Exception {
        String response = mockMvc.perform(multipart("/api/posts/{postId}/comments/{commentId}/reply", postId, commentId)
                        .param("content", content)
                        .param("anonymous", String.valueOf(anonymous))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractField(response, "id");
    }

    private String extractField(String response, String fieldName) {
        String tokenStart = "\"" + fieldName + "\":\"";
        int idStart = response.indexOf(tokenStart);
        int valueStart = idStart + tokenStart.length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    private byte[] pngBytes() {
        return new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D
        };
    }

    private void deleteUploadRoot() throws Exception {
        if (!Files.exists(UPLOAD_ROOT)) {
            return;
        }
        Files.walk(UPLOAD_ROOT)
                .sorted(Comparator.reverseOrder())
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (Exception exception) {
                        throw new IllegalStateException("Failed to clean upload root: " + path, exception);
                    }
                });
    }

    private long countStoredFiles() throws Exception {
        if (!Files.exists(UPLOAD_ROOT)) {
            return 0L;
        }
        return Files.walk(UPLOAD_ROOT)
                .filter(Files::isRegularFile)
                .count();
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties({JwtProperties.class, UploadProperties.class})
    @Import({
            MybatisConfig.class,
            AuthController.class,
            UserController.class,
            PostController.class,
            PostCommentController.class,
            UploadController.class,
            UploadMediaController.class,
            AuthServiceImpl.class,
            PostServiceImpl.class,
            PostCommentServiceImpl.class,
            UserProfileServiceImpl.class,
            UploadServiceImpl.class,
            UserAccountManagerImpl.class,
            AuthManagerImpl.class,
            NoopCommentActivityPublisher.class,
            UserNotificationManagerImpl.class,
            PostManagerImpl.class,
            PostCommentManagerImpl.class,
            UploadManagerImpl.class,
            SystemManagerImpl.class,
            AvatarUrlBuilder.class,
            SystemConvert.class,
            UserAccountConvert.class,
            PostConvert.class,
            CommentConvert.class,
            GlobalExceptionHandler.class,
            WebMvcConfig.class,
            TraceIdInterceptor.class,
            AuthInterceptor.class,
            JwtTokenService.class,
            HealthCheckServiceImpl.class
    })
    static class TestConfiguration {
    }
}
