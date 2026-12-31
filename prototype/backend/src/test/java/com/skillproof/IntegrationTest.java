package com.skillproof;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;

/** One MySQL container and application context shared by all integration tests. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "skillproof.seed.enabled=true",
        "skillproof.seed.password=" + IntegrationTest.PASSWORD,
        "skillproof.jwt.secret=test-only-secret-that-is-long-enough-123456"})
abstract class IntegrationTest {
    static final String PASSWORD = "test-only-password1";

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

    ResponseEntity<Map> call(HttpMethod method, String path, String token, Object body) {
        // The default client cannot read the body of a 401 answer to a POST.
        http.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return http.exchange(path, method, new HttpEntity<>(body, headers), Map.class);
    }

    ResponseEntity<Map> signIn(String email, String password) {
        return call(HttpMethod.POST, "/api/auth/sign-in", null, Map.of("email", email, "password", password));
    }

    String tokenFor(String account) {
        return (String) signIn(account + "@example.test", PASSWORD).getBody().get("token");
    }

    int auditCount(String eventType) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM audit_event WHERE event_type = ?", Integer.class,
                eventType);
    }
}
