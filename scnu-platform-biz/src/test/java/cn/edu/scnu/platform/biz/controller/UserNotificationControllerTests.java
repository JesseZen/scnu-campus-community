package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.config.AuthInterceptor;
import cn.edu.scnu.platform.biz.config.TraceIdInterceptor;
import cn.edu.scnu.platform.biz.config.WebMvcConfig;
import cn.edu.scnu.platform.biz.convert.CommentConvert;
import cn.edu.scnu.platform.biz.convert.NotificationConvert;
import cn.edu.scnu.platform.biz.convert.PostConvert;
import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.handler.GlobalExceptionHandler;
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
import cn.edu.scnu.platform.biz.service.impl.UserNotificationServiceImpl;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
import cn.edu.scnu.platform.common.config.properties.UploadProperties;
import cn.edu.scnu.platform.infra.config.MybatisConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 通知控制器测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest(
        classes = UserNotificationControllerTests.TestConfiguration.class,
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
                "scnu.upload.local-directory=${java.io.tmpdir}/scnu-platform-test/notifications",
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
class UserNotificationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listAndUnreadCountShouldReturnNewestFirstNotifications() throws Exception {
        String postAuthorToken = registerAndExtractToken("2021005001", "帖子作者", "student");
        String replyTargetToken = registerAndExtractToken("2021005002", "回复目标", "student");
        String actorToken = registerAndExtractToken("2021005003", "触发用户", "student");
        String postId = publishPostAndExtractId(postAuthorToken, "Notify post", "Notify post content", false);
        String commentId = publishCommentAndExtractId(replyTargetToken, postId, "Target comment", false);
        publishCommentAndExtractId(actorToken, postId, "Comment notice", false);
        replyCommentAndExtractId(actorToken, postId, commentId, "Reply notice", false);

        mockMvc.perform(get("/api/notifications")
                        .param("page", "1")
                        .param("pageSize", "10")
                        .header("Authorization", "Bearer " + replyTargetToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].type").value("reply"))
                .andExpect(jsonPath("$.data.records[0].postId").value(postId))
                .andExpect(jsonPath("$.data.records[0].isRead").value(false));

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + replyTargetToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.count").value(1));
    }

    @Test
    void readAndReadAllShouldUpdateNotificationState() throws Exception {
        String postAuthorToken = registerAndExtractToken("2021005004", "帖子作者二", "student");
        String actorToken = registerAndExtractToken("2021005005", "通知触发者", "student");
        String postId = publishPostAndExtractId(postAuthorToken, "Read post", "Read post content", false);
        String notificationId = publishCommentAndExtractNotificationId(actorToken, postAuthorToken, postId, "First notify");
        publishCommentAndExtractNotificationId(actorToken, postAuthorToken, postId, "Second notify");

        mockMvc.perform(put("/api/notifications/{id}/read", notificationId)
                        .header("Authorization", "Bearer " + postAuthorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").doesNotExist());

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + postAuthorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.count").value(1));

        mockMvc.perform(put("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + postAuthorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").doesNotExist());

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + postAuthorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.count").value(0));
    }

    @Test
    void notificationEndpointsShouldRejectUnauthorizedForbiddenAndMissingRequests() throws Exception {
        String postAuthorToken = registerAndExtractToken("2021005006", "帖子作者三", "student");
        String otherToken = registerAndExtractToken("2021005007", "其他用户", "student");
        String actorToken = registerAndExtractToken("2021005008", "评论用户二", "student");
        String postId = publishPostAndExtractId(postAuthorToken, "Forbidden post", "Forbidden content", false);
        String notificationId = publishCommentAndExtractNotificationId(actorToken, postAuthorToken, postId, "Forbidden notify");

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));

        mockMvc.perform(put("/api/notifications/{id}/read", notificationId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("A0306"));

        mockMvc.perform(put("/api/notifications/{id}/read", 999999L)
                        .header("Authorization", "Bearer " + postAuthorToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("A0407"));
    }

    private String publishCommentAndExtractNotificationId(String actorToken, String recipientToken, String postId,
            String content) throws Exception {
        publishCommentAndExtractId(actorToken, postId, content, false);
        String response = mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + recipientToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractField(response, "id");
    }

    private String registerAndExtractToken(String studentId, String name, String identity) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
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
        return extractField(response, "token");
    }

    private String publishPostAndExtractId(String token, String title, String content, Boolean anonymous)
            throws Exception {
        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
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

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties({JwtProperties.class, UploadProperties.class})
    @Import({
            MybatisConfig.class,
            AuthController.class,
            UserController.class,
            PostController.class,
            PostCommentController.class,
            UserNotificationController.class,
            UploadController.class,
            UploadMediaController.class,
            AuthServiceImpl.class,
            PostServiceImpl.class,
            PostCommentServiceImpl.class,
            UserProfileServiceImpl.class,
            UserNotificationServiceImpl.class,
            UploadServiceImpl.class,
            UserAccountManagerImpl.class,
            UserNotificationManagerImpl.class,
            AuthManagerImpl.class,
            NoopCommentActivityPublisher.class,
            PostManagerImpl.class,
            PostCommentManagerImpl.class,
            UploadManagerImpl.class,
            SystemManagerImpl.class,
            AvatarUrlBuilder.class,
            SystemConvert.class,
            UserAccountConvert.class,
            PostConvert.class,
            CommentConvert.class,
            NotificationConvert.class,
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
