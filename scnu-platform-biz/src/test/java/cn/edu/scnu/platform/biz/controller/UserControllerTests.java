package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.infra.config.MybatisConfig;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户控制器测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest(
        classes = UserControllerTests.TestConfiguration.class,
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
@Sql(statements = "DELETE FROM user_account", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicProfileShouldMaskPrivateFieldsForAnotherUser() throws Exception {
        String ownerResponse = registerAndExtractAuthResponse("2021006001", "资料本人", "student");
        String ownerId = extractField(ownerResponse, "id");
        String viewerToken = registerAndExtractToken("2021006002", "资料访客", "student");

        mockMvc.perform(get("/api/users/{id}", ownerId)
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value(Matchers.nullValue()))
                .andExpect(jsonPath("$.data.phone").value(Matchers.nullValue()));
    }

    @Test
    void currentUserProfileShouldReturnPrivateFieldsForSelfLookup() throws Exception {
        String ownerResponse = registerAndExtractAuthResponse("2021006003", "资料本人二", "student");
        String ownerId = extractField(ownerResponse, "id");
        String ownerToken = extractField(ownerResponse, "token");

        mockMvc.perform(get("/api/users/{id}", ownerId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value("2021006003"))
                .andExpect(jsonPath("$.data.phone").value("13800138000"))
                .andExpect(jsonPath("$.data.createTime").value(Matchers.matchesPattern(
                        "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:[+-]\\d{2}:\\d{2}|Z)$")));
    }

    @Test
    void getUserProfileShouldRejectMissingUser() throws Exception {
        String viewerToken = registerAndExtractToken("2021006004", "缺失访客", "student");

        mockMvc.perform(get("/api/users/{id}", 999999L)
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("A0404"));
    }

    @Test
    void updateProfileShouldPersistNamePhoneAndAvatar() throws Exception {
        String token = registerAndExtractToken("2021006005", "旧姓名", "student");

        mockMvc.perform(put("/api/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"新姓名",
                                  "phone":"13900139000",
                                  "avatar":"https://cdn.example/avatar.png"
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("新姓名"))
                .andExpect(jsonPath("$.data.phone").value("13900139000"))
                .andExpect(jsonPath("$.data.avatar").value("https://cdn.example/avatar.png"))
                .andExpect(jsonPath("$.data.createTime").value(Matchers.matchesPattern(
                        "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:[+-]\\d{2}:\\d{2}|Z)$")));
    }

    @Test
    void updateProfileShouldFallBackToGeneratedAvatarWhenAvatarIsBlank() throws Exception {
        String token = registerAndExtractToken("2021006007", "空头像用户", "student");

        mockMvc.perform(put("/api/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "avatar":""
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatar")
                        .value(Matchers.startsWith("/api/default-avatar?seed=2021006007")));
    }

    @Test
    void updateProfileShouldRejectInvalidPhone() throws Exception {
        String token = registerAndExtractToken("2021006006", "手机号校验", "student");

        mockMvc.perform(put("/api/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone":"123"
                                }
                                """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0421"));
    }

    @Test
    void updateProfileShouldRejectMissingToken() throws Exception {
        mockMvc.perform(put("/api/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone":"13900139000"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));
    }

    private String registerAndExtractToken(String studentId, String name, String identity) throws Exception {
        return extractField(registerAndExtractAuthResponse(studentId, name, identity), "token");
    }

    private String registerAndExtractAuthResponse(String studentId, String name, String identity) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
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
    }

    private String extractField(String response, String fieldName) {
        String fieldToken = "\"" + fieldName + "\":\"";
        int tokenStart = response.indexOf(fieldToken);
        int valueStart = tokenStart + fieldToken.length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @ConfigurationPropertiesScan(basePackages = "cn.edu.scnu.platform")
    @ComponentScan(basePackages = "cn.edu.scnu.platform")
    @Import(MybatisConfig.class)
    static class TestConfiguration {
    }
}
