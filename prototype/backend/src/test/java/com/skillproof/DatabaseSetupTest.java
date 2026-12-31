package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"skillproof.seed.enabled=true", "skillproof.seed.password=test-only-password1"})
class DatabaseSetupTest {
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("skillproof")
            .withUrlParam("allowPublicKeyRetrieval", "true")
            .withUrlParam("useSSL", "false");

    static {
        MYSQL.start();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("APP_DB_PASSWORD", () -> "test-only-app");
        registry.add("DB_MIGRATION_PASSWORD", MYSQL::getPassword);
    }

    @Autowired JdbcTemplate jdbc;
    @Autowired TestRestTemplate http;

    @Test
    void applicationConnectsWithTheRestrictedAccount() {
        assertThat(jdbc.queryForObject("SELECT CURRENT_USER()", String.class)).startsWith("skillproof_app@");
    }

    @Test
    void healthReportsDatabaseUp() {
        assertThat(http.getForObject("/api/health", String.class)).contains("\"database\":\"UP\"");
    }

    @Test
    void seedCreatesSyntheticUsersOnly() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM app_user", Integer.class)).isEqualTo(7);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM app_user WHERE email NOT LIKE '%@example.test'", Integer.class)).isZero();
    }

    @Test
    void auditLogCannotBeChangedOrDeleted() {
        assertThatThrownBy(() -> jdbc.update("UPDATE audit_event SET actor_role = 'x'"))
                .hasStackTraceContaining("UPDATE command denied");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM audit_event"))
                .hasStackTraceContaining("DELETE command denied");
    }

    @Test
    void credentialsAndGrantsCannotBeDeleted() {
        assertThatThrownBy(() -> jdbc.update("DELETE FROM credential"))
                .hasStackTraceContaining("DELETE command denied");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM share_grant"))
                .hasStackTraceContaining("DELETE command denied");
    }
}
