package cn.edu.scnu.platform.biz.controller;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockReset;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import cn.edu.scnu.platform.biz.config.AuthInterceptor;
import cn.edu.scnu.platform.biz.config.TraceIdInterceptor;
import cn.edu.scnu.platform.biz.config.WebMvcConfig;
import cn.edu.scnu.platform.biz.controller.AuthController;
import cn.edu.scnu.platform.biz.controller.UploadController;
import cn.edu.scnu.platform.biz.controller.UploadMediaController;
import cn.edu.scnu.platform.biz.controller.UserController;
import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.convert.UserAccountConvert;
import cn.edu.scnu.platform.biz.dao.UploadFileDao;
import cn.edu.scnu.platform.biz.handler.GlobalExceptionHandler;
import cn.edu.scnu.platform.biz.manager.impl.AuthManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.SystemManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UploadManagerImpl;
import cn.edu.scnu.platform.biz.manager.impl.UserAccountManagerImpl;
import cn.edu.scnu.platform.biz.service.impl.AuthServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.HealthCheckServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.UploadServiceImpl;
import cn.edu.scnu.platform.biz.service.impl.UserProfileServiceImpl;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;
import cn.edu.scnu.platform.common.config.properties.UploadProperties;
import cn.edu.scnu.platform.infra.config.MybatisConfig;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 上传控制器测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest(
        classes = UploadControllerTests.TestConfiguration.class,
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
                "scnu.upload.local-directory=${java.io.tmpdir}/scnu-platform-test/uploads",
                "spring.data.redis.host=localhost",
                "spring.data.redis.port=6379"
        }
)
@AutoConfigureMockMvc
@Sql(statements = "DELETE FROM user_account", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class UploadControllerTests {

    private static final Pattern URL_PATTERN = Pattern.compile("^http://localhost:8080/api/uploads/.+");
    private static final Path UPLOAD_ROOT = Path.of(System.getProperty("java.io.tmpdir"),
            "scnu-platform-test", "uploads");

    @Autowired
    private MockMvc mockMvc;

    @SpyBean(reset = MockReset.AFTER)
    private UploadFileDao uploadFileDao;

    @BeforeEach
    void setUp() throws Exception {
        deleteUploadRoot();
    }

    @AfterEach
    void tearDown() throws Exception {
        deleteUploadRoot();
    }

    @Test
    void uploadShouldPersistMetadataAndReturnUrlForAuthenticatedUser() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", startsWith("http://localhost:8080/api/uploads/")));
    }

    @Test
    void uploadShouldRejectUnsupportedContentType() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "bad.txt", "text/plain", "bad".getBytes(StandardCharsets.UTF_8)))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0701"));
    }

    @Test
    void uploadShouldDefaultTypeToPostWhenTypeMissing() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", startsWith("http://localhost:8080/api/uploads/post/")));
    }

    @Test
    void uploadShouldDefaultTypeToPostWhenTypeBlank() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "   ")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", startsWith("http://localhost:8080/api/uploads/post/")));
    }

    @Test
    void uploadShouldRejectUnsupportedType() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("A0421"));
    }

    @Test
    void uploadShouldAcceptDetectedImageEvenWhenDeclaredContentTypeIsWrong() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "text/plain", pngBytes()))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", startsWith("http://localhost:8080/api/uploads/avatar/")));
    }

    @Test
    void uploadShouldAcceptWebpImage() throws Exception {
        String token = registerAndExtractToken();
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.webp", "image/webp", webpBytes()))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", startsWith("http://localhost:8080/api/uploads/avatar/")));
    }

    @Test
    void uploadShouldRejectMissingToken() throws Exception {
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "avatar"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("A0301"));
    }

    @Test
    void uploadedUrlShouldBeAccessibleAfterSuccessfulUpload() throws Exception {
        String token = registerAndExtractToken();
        String response = mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String url = extractUrl(response);
        mockMvc.perform(get(URI.create(url).getPath())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void orphanUploadPathShouldReturnNotFoundWithoutMetadata() throws Exception {
        Path orphanPath = UPLOAD_ROOT.resolve("avatar/2026/06/17/orphan.png");
        Files.createDirectories(orphanPath.getParent());
        Files.write(orphanPath, pngBytes());
        mockMvc.perform(get("/api/uploads/avatar/2026/06/17/orphan.png"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("A0404"));
    }

    @Test
    void uploadShouldTranslatePersistenceFailureAndCleanStoredFile() throws Exception {
        String token = registerAndExtractToken();
        doThrow(new RuntimeException("mock persistence failure")).when(uploadFileDao).insert(any());
        mockMvc.perform(multipart("/api/upload/image")
                        .file(new MockMultipartFile("file", "demo.png", "image/png", pngBytes()))
                        .param("type", "avatar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("B0710"));
        long uploadFileCount = countStoredFiles();
        if (uploadFileCount != 0L) {
            throw new AssertionError("Expected stored files to be cleaned up, actual count: " + uploadFileCount);
        }
    }

    private String registerAndExtractToken() throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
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
                .andReturn()
                .getResponse()
                .getContentAsString();
        int tokenStart = response.indexOf("\"token\":\"");
        int valueStart = tokenStart + "\"token\":\"".length();
        int valueEnd = response.indexOf('"', valueStart);
        return response.substring(valueStart, valueEnd);
    }

    private String extractUrl(String response) {
        int urlStart = response.indexOf("\"url\":\"");
        int valueStart = urlStart + "\"url\":\"".length();
        int valueEnd = response.indexOf('"', valueStart);
        String url = response.substring(valueStart, valueEnd);
        if (!URL_PATTERN.matcher(url).matches()) {
            throw new AssertionError("Unexpected upload url: " + url);
        }
        return url;
    }

    private byte[] pngBytes() {
        return new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D
        };
    }

    private byte[] webpBytes() {
        return new byte[] {
                0x52, 0x49, 0x46, 0x46,
                0x24, 0x00, 0x00, 0x00,
                0x57, 0x45, 0x42, 0x50,
                0x56, 0x50, 0x38, 0x20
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
            UploadController.class,
            UploadMediaController.class,
            AuthServiceImpl.class,
            UserProfileServiceImpl.class,
            UploadServiceImpl.class,
            UserAccountManagerImpl.class,
            AuthManagerImpl.class,
            UploadManagerImpl.class,
            SystemManagerImpl.class,
            AvatarUrlBuilder.class,
            SystemConvert.class,
            UserAccountConvert.class,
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
