package cn.edu.scnu.platform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 演示数据迁移测试。
 */
@SpringBootTest
@ActiveProfiles("test")
class DemoSeedMigrationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayShouldSeedDemoContentForShowcase() {
        Integer demoUserCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_account WHERE student_id = '2026004001'",
                Integer.class);
        Integer postCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post", Integer.class);
        Integer commentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_comment", Integer.class);
        Integer notificationCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_notification WHERE recipient_user_id = (SELECT id FROM user_account WHERE student_id = '2026004001')",
                Integer.class);
        String passwordHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM user_account WHERE student_id = '2026004001'",
                String.class);

        assertNotNull(demoUserCount);
        assertNotNull(postCount);
        assertNotNull(commentCount);
        assertNotNull(notificationCount);
        assertNotNull(passwordHash);
        assertTrue(demoUserCount >= 1);
        assertTrue(postCount >= 15);
        assertTrue(commentCount >= 18);
        assertTrue(notificationCount >= 10);
        assertTrue(new BCryptPasswordEncoder().matches("123456", passwordHash));
    }
}
