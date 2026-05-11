package cn.edu.scnu.platform.biz.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import cn.edu.scnu.platform.biz.config.AuthInterceptor;
import cn.edu.scnu.platform.biz.config.TraceIdInterceptor;
import cn.edu.scnu.platform.biz.config.WebMvcConfig;
import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.handler.GlobalExceptionHandler;
import cn.edu.scnu.platform.biz.manager.impl.SystemManagerImpl;
import cn.edu.scnu.platform.biz.service.impl.HealthCheckServiceImpl;
import cn.edu.scnu.platform.biz.support.JwtTokenService;
import cn.edu.scnu.platform.common.config.properties.JwtProperties;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = HealthCheckControllerTests.TestConfiguration.class,
        properties = {
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration",
                "scnu.jwt.secret=change-this-in-real-env-change-this-secret",
                "scnu.jwt.issuer=scnu-platform-test",
                "scnu.jwt.expiration-minutes=120"
        }
)
@AutoConfigureMockMvc
class HealthCheckControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReturnsUnifiedResponse() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(result -> {
                    String traceId = result.getResponse().getHeader("X-Trace-Id");
                    if (traceId == null || traceId.isBlank()) {
                        throw new AssertionError("Expected X-Trace-Id response header to be populated");
                    }
                })
                .andExpect(jsonPath("$.data.status").value("UP"));
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties(JwtProperties.class)
    @Import({
            HealthCheckController.class,
            HealthCheckServiceImpl.class,
            SystemManagerImpl.class,
            SystemConvert.class,
            GlobalExceptionHandler.class,
            WebMvcConfig.class,
            TraceIdInterceptor.class,
            AuthInterceptor.class,
            JwtTokenService.class
    })
    static class TestConfiguration {
    }
}
