package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.config.AuthInterceptor;
import cn.edu.scnu.platform.biz.config.TraceIdInterceptor;
import cn.edu.scnu.platform.biz.config.WebMvcConfig;
import cn.edu.scnu.platform.biz.convert.PostConvert;
import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.handler.GlobalExceptionHandler;
import cn.edu.scnu.platform.biz.manager.impl.AuthManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.PostManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.SystemManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UserAccountManagerImpl;
import cn.edu.scnu.platform.biz.service.impl.AuthServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.HealthCheckServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.PostServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.UserProfileServiceImpl;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 帖子控制器测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest(
        classes = PostControllerTests.TestConfiguration.class,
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
                "spring.data.redis.host=localhost",
                "spring.data.redis.port=6379"
        }
)
@AutoConfigureMockMvc
@Sql(statements = {
        "DELETE FROM post_image",
        "DELETE FROM post",
        "DELETE FROM user_account"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PostControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publishShouldReturnPostPayloadAndIncrementAuthorCounter() throws Exception {
        String token = registerAndExtractToken("2021002001", "张三", "student");

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Hello post",
                                  "content":"Hello content",
                                  "category":"social",
                                  "anonymous":false,
                                  "images":["/api/uploads/post/demo.png"]
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").isString())
                .andExpect(jsonPath("$.data.title").value("Hello post"))
                .andExpect(jsonPath("$.data.category").value("social"))
                .andExpect(jsonPath("$.data.images[0]").value("/api/uploads/post/demo.png"))
                .andExpect(jsonPath("$.data.authorName").value("张三"))
                .andExpect(jsonPath("$.data.isTop").value(false))
                .andExpect(jsonPath("$.data.isEssence").value(false));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.postCount").value(1));
    }

    @Test
    void listDetailAndSearchShouldReturnActivePostsWithStablePagination() throws Exception {
        String token = registerAndExtractToken("2021002002", "李四", "student");
        String postId = publishAndExtractId(token, "Searchable post", "Find this content", "competition", false);

        mockMvc.perform(get("/api/posts")
                        .param("page", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records", hasSize(1)));

        mockMvc.perform(get("/api/posts/category/competition")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(postId));

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Searchable post"));

        mockMvc.perform(get("/api/posts/search")
                        .param("keyword", "Find")
                        .param("category", "competition")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(postId));
    }

    @Test
    void moderationAndDeleteShouldEnforcePermissions() throws Exception {
        String authorToken = registerAndExtractToken("2021002003", "王五", "student");
        String otherToken = registerAndExtractToken("2021002004", "赵六", "student");
        String teacherToken = registerAndExtractToken("202600100001", "教师", "teacher");
        String postId = publishAndExtractId(authorToken, "Permission post", "Permission content", "qa", false);

        mockMvc.perform(put("/api/posts/{id}/top", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"top\":true}")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("A0304"));

        mockMvc.perform(put("/api/posts/{id}/top", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"top\":true}")
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isTop").value(true));

        mockMvc.perform(put("/api/posts/{id}/essence", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"essence\":true}")
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isEssence").value(true));

        mockMvc.perform(delete("/api/posts/{id}", postId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("A0304"));

        mockMvc.perform(delete("/api/posts/{id}", postId)
                        .header("Authorization", "Bearer " + authorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").doesNotExist());

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("A0405"));
    }

    @Test
    void anonymousPostShouldMaskPublicAuthorFieldsButKeepAuthorPermission() throws Exception {
        String authorToken = registerAndExtractToken("2021002006", "真实作者", "student");
        String postId = publishAndExtractId(authorToken, "Anonymous post", "Anonymous content", "social", true);

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.anonymous").value(true))
                .andExpect(jsonPath("$.data.authorName").value("匿名用户"))
                .andExpect(jsonPath("$.data.anonymousName").value("匿名用户"))
                .andExpect(jsonPath("$.data.authorAvatar").value(""))
                .andExpect(jsonPath("$.data.authorId").isString());

        mockMvc.perform(delete("/api/posts/{id}", postId)
                        .header("Authorization", "Bearer " + authorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void publishShouldRejectInvalidCategoryTooManyImagesAndSensitiveContent() throws Exception {
        String token = registerAndExtractToken("2021002005", "敏感词用户", "student");

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Hello post",
                                  "content":"Hello content",
                                  "category":"bad",
                                  "anonymous":false,
                                  "images":[]
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0421"));

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Hello post",
                                  "content":"Hello content",
                                  "category":"social",
                                  "anonymous":false,
                                  "images":["1","2","3","4","5","6","7","8","9","10"]
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0423"));

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"违规内容帖子",
                                  "content":"Hello content",
                                  "category":"social",
                                  "anonymous":false,
                                  "images":[]
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0422"));
    }

    @Test
    void publishShouldRejectMissingToken() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Hello post",
                                  "content":"Hello content",
                                  "category":"social",
                                  "anonymous":false,
                                  "images":[]
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));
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
        int tokenStart = response.indexOf("\"token\":\"");
        int valueStart = tokenStart + "\"token\":\"".length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    private String publishAndExtractId(String token, String title, String content, String category, Boolean anonymous)
            throws Exception {
        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"%s",
                                  "content":"%s",
                                  "category":"%s",
                                  "anonymous":%s,
                                  "images":[]
                                }
                                """.formatted(title, content, category, anonymous))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        int idStart = response.indexOf("\"id\":\"");
        int valueStart = idStart + "\"id\":\"".length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties(JwtProperties.class)
    @Import({
            MybatisConfig.class,
            AuthController.class,
            UserController.class,
            PostController.class,
            AuthServiceImpl.class,
            PostServiceImpl.class,
            UserProfileServiceImpl.class,
            UserAccountManagerImpl.class,
            AuthManagerImpl.class,
            PostManagerImpl.class,
            SystemManagerImpl.class,
            SystemConvert.class,
            UserAccountConvert.class,
            PostConvert.class,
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
