package cn.edu.scnu.platform.biz.controller;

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

import cn.edu.scnu.platform.infra.config.MybatisConfig;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = AuthControllerTests.TestConfiguration.class,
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
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerShouldPersistAccountAndReturnTokenPayload() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":"2021001001",
                                  "name":"张三",
                                  "phone":"13800138000",
                                  "identity":"student",
                                  "password":"123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.userInfo.studentId").value("2021001001"))
                .andExpect(jsonPath("$.data.userInfo.avatar")
                        .value(startsWith("/api/default-avatar?seed=2021001001")));
    }

    @Test
    void registerShouldAlwaysCreateStudentAccountWhenTeacherIdentityIsRequested() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":"2021001002",
                                  "name":"教师申请人",
                                  "phone":"13800138002",
                                  "identity":"teacher",
                                  "password":"123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userInfo.identity").value("student"));
    }

    @Test
    void registerShouldRejectDuplicateAccount() throws Exception {
        registerDefaultAccount();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defaultRegisterRequest()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0111"));
    }

    @Test
    void loginShouldRejectUnknownAccount() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username":"2021001999",
                                  "password":"123456"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0201"));
    }

    @Test
    void loginShouldRejectWrongPassword() throws Exception {
        registerDefaultAccount();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username":"2021001001",
                                  "password":"654321"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0210"));
    }

    @Test
    void loginShouldRejectShortWrongPasswordAsInvalidCredentials() throws Exception {
        registerDefaultAccount();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username":"2021001001",
                                  "password":"123"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0210"));
    }

    @Test
    void currentUserShouldRejectMissingToken() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));
    }

    @Test
    void currentUserShouldReturnOwnProfileWhenBearerTokenIsValid() throws Exception {
        String token = registerAndExtractToken();

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value("2021001001"))
                .andExpect(jsonPath("$.data.phone").value("13800138000"));
    }

    @Test
    void logoutShouldReturnSuccessWhenBearerTokenIsValid() throws Exception {
        String token = registerAndExtractToken();

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void logoutShouldRejectMissingToken() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));
    }

    @Test
    void defaultAvatarShouldBePublicSvg() throws Exception {
        mockMvc.perform(get("/api/default-avatar")
                        .param("seed", "2021001001")
                        .param("name", "张三"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/svg+xml"));
    }

    private void registerDefaultAccount() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defaultRegisterRequest()))
                .andExpect(status().isOk());
    }

    private String registerAndExtractToken() throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defaultRegisterRequest()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        int tokenStart = response.indexOf("\"token\":\"");
        int valueStart = tokenStart + "\"token\":\"".length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    private String defaultRegisterRequest() {
        return """
                {
                  "studentId":"2021001001",
                  "name":"张三",
                  "phone":"13800138000",
                  "identity":"student",
                  "password":"123456"
                }
                """;
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @ConfigurationPropertiesScan(basePackages = "cn.edu.scnu.platform")
    @ComponentScan(basePackages = "cn.edu.scnu.platform")
    @Import(MybatisConfig.class)
    static class TestConfiguration {
    }
}
