package cn.edu.scnu.platform;

import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 数据库迁移基线测试。
 *
 * @author Jesse Zen
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(statements = "DELETE FROM user_account", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class MigrationBaselineTests {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserAccountDao userAccountDao;

    @Test
    void flywayShouldRecordBaselineMigration() {
        assertTrue(flyway.info().applied().length >= 1);
        Integer appliedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = TRUE",
                Integer.class);
        assertNotNull(appliedCount);
        assertTrue(appliedCount >= 1);
    }

    @Test
    void migrationShouldCreateUserAccountColumnsForMapper() {
        List<String> columnNames = jdbcTemplate.queryForList(
                "SELECT LOWER(column_name) FROM information_schema.columns WHERE LOWER(table_name) = 'user_account'",
                String.class);

        assertTrue(columnNames.contains("id"));
        assertTrue(columnNames.contains("student_id"));
        assertTrue(columnNames.contains("name"));
        assertTrue(columnNames.contains("phone"));
        assertTrue(columnNames.contains("identity"));
        assertTrue(columnNames.contains("password_hash"));
        assertTrue(columnNames.contains("avatar"));
        assertTrue(columnNames.contains("post_count"));
        assertTrue(columnNames.contains("comment_count"));
        assertTrue(columnNames.contains("status"));
        assertTrue(columnNames.contains("create_time"));
        assertTrue(columnNames.contains("update_time"));
    }

    @Test
    void userAccountDaoShouldInsertAndReadAfterMigration() {
        UserAccountDO userAccountDO = new UserAccountDO();
        userAccountDO.setStudentId("2026001001");
        userAccountDO.setName("Migration Test");
        userAccountDO.setPhone("13800138000");
        userAccountDO.setIdentity(UserIdentityEnum.STUDENT.getCode());
        userAccountDO.setPasswordHash("hashed-password");
        userAccountDO.setAvatar("");
        userAccountDO.setPostCount(0L);
        userAccountDO.setCommentCount(0L);
        userAccountDO.setStatus("enabled");
        LocalDateTime now = LocalDateTime.of(2026, 6, 17, 10, 0, 0);
        userAccountDO.setCreateTime(now);
        userAccountDO.setUpdateTime(now);

        int inserted = userAccountDao.insert(userAccountDO);
        UserAccountDO saved = userAccountDao.findByStudentId("2026001001");

        assertEquals(1, inserted);
        assertNotNull(userAccountDO.getId());
        assertNotNull(saved);
        assertEquals("Migration Test", saved.getName());
        assertEquals(UserIdentityEnum.STUDENT.getCode(), saved.getIdentity());
    }

    @Test
    void uploadFileTableShouldExistAfterMigration() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ResultSet resultSet = connection.getMetaData().getColumns(null, null, "upload_file", "storage_key");
            assertTrue(resultSet.next());
        }
    }

    @Test
    void flywayShouldCreatePostTables() {
        Long postCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post", Long.class);
        Long postImageCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_image", Long.class);

        assertNotNull(postCount);
        assertNotNull(postImageCount);
    }

    @Test
    void flywayShouldCreateCommentTables() {
        Long commentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_comment", Long.class);
        Long commentImageCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comment_image", Long.class);

        assertNotNull(commentCount);
        assertNotNull(commentImageCount);
    }

    @Test
    void commentImageTableShouldContainUploaderColumnAfterMigration() {
        List<String> columnNames = jdbcTemplate.queryForList(
                "SELECT LOWER(column_name) FROM information_schema.columns WHERE LOWER(table_name) = 'comment_image'",
                String.class);

        assertTrue(columnNames.contains("uploader_id"));
    }

    @Test
    void latestMigrationShouldRemoveCommentImagesBelongingToDeletedComments() {
        String url = "jdbc:h2:mem:migration_cleanup_" + System.nanoTime() + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false";
        DriverManagerDataSource migrationDataSource = new DriverManagerDataSource(url, "sa", "");
        migrationDataSource.setDriverClassName("org.h2.Driver");

        Flyway.configure()
                .dataSource(migrationDataSource)
                .locations("classpath:db/migration")
                .target("5")
                .load()
                .migrate();

        JdbcTemplate migrationJdbcTemplate = new JdbcTemplate(migrationDataSource);
        migrationJdbcTemplate.execute("""
                INSERT INTO post_comment (
                    id, post_id, parent_id, reply_to_user_id, reply_to_name, content,
                    author_id, author_name, author_avatar, anonymous, anonymous_name,
                    anonymous_avatar, status, create_time, update_time
                ) VALUES
                    (1001, 2001, 0, NULL, NULL, 'deleted comment', 3001, 'Deleted Author', '', FALSE, '匿名用户', '', 'deleted', TIMESTAMP '2026-07-01 10:00:00', TIMESTAMP '2026-07-01 10:00:00'),
                    (1002, 2001, 0, NULL, NULL, 'active comment', 3001, 'Deleted Author', '', FALSE, '匿名用户', '', 'active', TIMESTAMP '2026-07-01 10:01:00', TIMESTAMP '2026-07-01 10:01:00')
                """);
        migrationJdbcTemplate.execute("""
                INSERT INTO comment_image (
                    id, comment_id, image_url, sort_order, create_time, uploader_id
                ) VALUES
                    (5001, 1001, 'http://localhost:8080/api/uploads/comment/deleted.png', 0, TIMESTAMP '2026-07-01 10:00:00', 3001),
                    (5002, 1002, 'http://localhost:8080/api/uploads/comment/active.png', 0, TIMESTAMP '2026-07-01 10:01:00', 3001)
                """);

        Flyway.configure()
                .dataSource(migrationDataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        Integer deletedCommentImageCount = migrationJdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM comment_image ci
                        INNER JOIN post_comment pc ON pc.id = ci.comment_id
                        WHERE pc.status = 'deleted'
                        """,
                Integer.class);
        Integer activeCommentImageCount = migrationJdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM comment_image ci
                        INNER JOIN post_comment pc ON pc.id = ci.comment_id
                        WHERE pc.status = 'active'
                        """,
                Integer.class);

        assertEquals(0, deletedCommentImageCount);
        assertEquals(1, activeCommentImageCount);
    }

    @Test
    void flywayShouldCreateNotificationTable() {
        Long notificationCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user_notification", Long.class);

        assertNotNull(notificationCount);
    }
}
