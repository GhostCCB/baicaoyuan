package com.baicaoyuan.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/migration/mysql/V4__reports_and_announcements.sql")));
    }

    @Test
    void legacySqlScriptsAreArchivedOutsideActiveInitializationPath() {
        assertTrue(Files.notExists(root.resolve("src/main/resources/sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/legacy/init-h2.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/legacy/init.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/legacy/init_test_data.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/legacy/upgrade-2026-06-12-caregiver-operations.sql")));
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/db/legacy/upgrade-2026-06-17-activity-feedback.sql")));
    }

    @Test
    void productionMigrationRunbookCoversBackupRollbackAndVerification() throws Exception {
        Path runbook = root.getParent().resolve("docs/数据库迁移与回滚手册.md");
        assertTrue(Files.isRegularFile(runbook));

        String content = Files.readString(runbook);
        assertTrue(content.contains("## 1. 适用范围"));
        assertTrue(content.contains("## 2. 上线前备份"));
        assertTrue(content.contains("## 3. 迁移执行流程"));
        assertTrue(content.contains("## 4. 失败回滚流程"));
        assertTrue(content.contains("## 5. 上线后验收"));
        assertTrue(content.contains("## 6. 记录与责任人"));
        assertTrue(content.contains("mysqldump"));
        assertTrue(content.contains("flyway_schema_history"));
        assertTrue(content.contains("baseline-on-migrate"));
        assertTrue(content.contains("validate-on-migrate"));
    }

    @Test
    void mysqlMigrationsCoverEntityTablesUsedByApplication() throws Exception {
        String mysqlMigrations = readAllSqlFiles("src/main/resources/db/migration/mysql");
        List<String> entityTables = scanEntityTableNames();

        for (String table : entityTables) {
            assertTrue(containsCreateTable(mysqlMigrations, table), "MySQL migrations should create " + table);
        }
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

    private boolean containsCreateTable(String sql, String tableName) {
        Pattern pattern = Pattern.compile(
                "(?is)\\bcreate\\s+table\\s+(?:if\\s+not\\s+exists\\s+)?`?" + Pattern.quote(tableName) + "`?\\s*\\("
        );
        return pattern.matcher(sql).find();
    }

    private String readAllSqlFiles(String relativeDirectory) throws Exception {
        Path directory = root.resolve(relativeDirectory);
        try (Stream<Path> files = Files.list(directory)) {
            StringBuilder sql = new StringBuilder();
            for (Path path : files
                    .filter(file -> file.getFileName().toString().matches("V\\d+__.+\\.sql"))
                    .sorted(Comparator.comparing(Path::getFileName))
                    .toList()) {
                sql.append(Files.readString(path)).append('\n');
            }
            return sql.toString();
        }
    }

    private List<String> scanEntityTableNames() throws Exception {
        Path entityDirectory = root.resolve("src/main/java/com/baicaoyuan/entity");
        Pattern tableNamePattern = Pattern.compile("@TableName\\(\"([^\"]+)\"\\)");
        try (Stream<Path> files = Files.list(entityDirectory)) {
            return files
                    .filter(file -> file.getFileName().toString().endsWith(".java"))
                    .map(path -> {
                        try {
                            var matcher = tableNamePattern.matcher(Files.readString(path));
                            return matcher.find() ? matcher.group(1) : null;
                        } catch (Exception e) {
                            throw new IllegalStateException("Failed to scan entity table name from " + path, e);
                        }
                    })
                    .filter(table -> table != null && !table.isBlank())
                    .sorted()
                    .toList();
        }
    }

    private int count(java.sql.Statement statement, String sql) throws Exception {
        try (var resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
