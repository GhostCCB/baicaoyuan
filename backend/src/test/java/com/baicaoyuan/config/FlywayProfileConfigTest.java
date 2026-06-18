package com.baicaoyuan.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlywayProfileConfigTest {

    private final Path root = Path.of("").toAbsolutePath();

    @Test
    void backendUsesFlywayForVersionedDatabaseMigrations() throws Exception {
        String pom = read("pom.xml");
        assertTrue(pom.contains("<artifactId>flyway-core</artifactId>"));
        assertTrue(pom.contains("<artifactId>flyway-mysql</artifactId>"));

        String baseConfig = read("src/main/resources/application.yml");
        assertTrue(baseConfig.contains("flyway:"));
        assertTrue(baseConfig.contains("baseline-on-migrate: true"));

        String demoConfig = read("src/main/resources/application-demo.yml");
        assertTrue(demoConfig.contains("classpath:db/migration/h2"));
        assertTrue(demoConfig.contains("sql:") && demoConfig.contains("mode: never"));

        String devConfig = read("src/main/resources/application-dev.yml");
        String prodConfig = read("src/main/resources/application-prod.yml");
        assertTrue(devConfig.contains("classpath:db/migration/mysql"));
        assertTrue(prodConfig.contains("classpath:db/migration/mysql"));
    }

    @Test
    void migrationScriptsExistForDemoH2AndMySqlProfiles() {
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/migration/h2/V1__demo_schema_and_seed.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/migration/mysql/V1__baseline_schema.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/migration/mysql/V2__caregiver_operations.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/migration/mysql/V3__activity_feedback.sql")));
    }

    @Test
    void demoH2MigrationBuildsSchemaAndSeedData() throws Exception {
        String url = "jdbc:h2:mem:baicaoyuan_flyway_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1";

        Flyway.configure()
                .dataSource(url, "sa", "")
                .locations("classpath:db/migration/h2")
                .cleanDisabled(false)
                .load()
                .migrate();

        try (var connection = DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement()) {
            assertEquals(1, count(statement, "SELECT COUNT(*) FROM sys_user WHERE username = 'admin'"));
            assertEquals(1, count(statement, "SELECT COUNT(*) FROM sys_user WHERE username = 'center'"));
            assertEquals(1, count(statement, "SELECT COUNT(*) FROM sys_user WHERE username = 'caregiver'"));
            assertEquals(1, count(statement, "SELECT COUNT(*) FROM sys_user WHERE username = '123'"));
            assertEquals(1, count(statement, "SELECT COUNT(*) FROM sys_user WHERE username = 'elderly'"));
            assertTrue(count(statement, "SELECT COUNT(*) FROM caregiver_schedule") > 0);
            assertTrue(count(statement, "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '1'") > 0);
        }
    }

    private String read(String relativePath) throws Exception {
        return Files.readString(root.resolve(relativePath));
    }

    private int count(java.sql.Statement statement, String sql) throws Exception {
        try (var resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
