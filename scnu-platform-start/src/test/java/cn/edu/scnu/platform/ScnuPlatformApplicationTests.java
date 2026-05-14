package cn.edu.scnu.platform;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * SCNU 平台启动测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest
@ActiveProfiles("test")
class ScnuPlatformApplicationTests {

    @Autowired
    private Flyway flyway;

    @Test
    void contextLoads() {
        assertNotNull(flyway);
    }
}
