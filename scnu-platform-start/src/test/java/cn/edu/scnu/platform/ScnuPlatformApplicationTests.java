package cn.edu.scnu.platform;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertTrue(flyway.info().applied().length >= 1);
    }
}
