package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;

import com.skillproof.audit.AuditHash;
import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.Actor;
import com.skillproof.audit.EventType;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class AuthTest extends IntegrationTest {
    @Autowired AuditRecorder audit;
    @Autowired JwtEncoder encoder;

    @Test
    void signInReturnsTokenAndRoleAndIsAudited() {
        int before = auditCount("USER_LOGIN");
        var response = signIn("LEARNER01@example.test", PASSWORD);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).containsEntry("role", "LEARNER").containsKey("token");
        assertThat(auditCount("USER_LOGIN")).isEqualTo(before + 1);
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() {
        var wrong = signIn("learner01@example.test", "not-the-password1");
        var unknown = signIn("nobody@example.test", "not-the-password1");
        assertThat(wrong.getStatusCode().value()).isEqualTo(401);
        assertThat(unknown.getStatusCode().value()).isEqualTo(401);
        assertThat(wrong.getBody()).isEqualTo(unknown.getBody());
    }

    @Test
    void verifierCanRegisterOnce() {
        Map<String, String> form = Map.of("fullName", "Verifier Test 03", "organisationName", "Example 03",
                "email", "verifier03@example.test", "password", PASSWORD);
        int before = auditCount("USER_REGISTERED");
        assertThat(register(form)).isEqualTo(201);
        assertThat(register(form)).isEqualTo(409);
        assertThat(auditCount("USER_REGISTERED")).isEqualTo(before + 1);
        assertThat(signIn("verifier03@example.test", PASSWORD).getBody()).containsEntry("role", "VERIFIER");
    }

    @Test
    void weakPasswordIsRefused() {
        assertThat(register(Map.of("fullName", "Weak", "organisationName", "Example",
                "email", "weak@example.test", "password", "onlyletters"))).isEqualTo(400);
    }

    @ParameterizedTest
    @CsvSource({
            "learner01, /api/admin/users", "learner01, /api/competencies", "learner01, /api/verification/checks",
            "verifier01, /api/admin/users", "verifier01, /api/portfolio", "verifier01, /api/history",
            "staff01, /api/admin/users", "staff01, /api/portfolio", "staff01, /api/shares",
            "admin01, /api/competencies", "admin01, /api/portfolio", "admin01, /api/verification/checks"})
    void endpointsOfOtherRolesAreForbiddenAndAudited(String account, String path) {
        String token = tokenFor(account);
        int before = auditCount("ACCESS_DENIED");
        assertThat(call(HttpMethod.GET, path, token, null).getStatusCode().value()).isEqualTo(403);
        assertThat(auditCount("ACCESS_DENIED")).isEqualTo(before + 1);
    }

    @Test
    void protectedEndpointNeedsAValidToken() {
        assertThat(status(null)).isEqualTo(401);
        String token = tokenFor("learner01");
        assertThat(status(token)).isEqualTo(200);
        assertThat(status(token.substring(0, token.length() - 4) + "AAAA")).isEqualTo(401);
    }

    @Test
    void expiredTokenIsRefused() {
        String id = jdbc.queryForObject("SELECT id FROM app_user WHERE email = 'learner01@example.test'",
                String.class);
        Instant past = Instant.now().minusSeconds(7200);
        String expired = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().subject(id).issuedAt(past).expiresAt(past.plusSeconds(3600)).build()))
                .getTokenValue();
        assertThat(status(expired)).isEqualTo(401);
    }

    @Test
    void disabledAccountLosesAccessAtOnce() {
        register(Map.of("fullName", "Verifier Test 04", "organisationName", "Example 04",
                "email", "verifier04@example.test", "password", PASSWORD));
        String token = tokenFor("verifier04");
        jdbc.update("UPDATE app_user SET account_status = 'DISABLED' WHERE email = 'verifier04@example.test'");
        assertThat(status(token)).isEqualTo(401);
        assertThat(signIn("verifier04@example.test", PASSWORD).getBody())
                .containsEntry("message", "Account not active");
    }

    @Test
    void staffOfSuspendedOrganisationCannotSignIn() {
        setOrganisationStatus("SUSPENDED");
        try {
            assertThat(signIn("staff02@example.test", PASSWORD).getStatusCode().value()).isEqualTo(401);
        } finally {
            setOrganisationStatus("APPROVED");
        }
    }

    @Test
    void auditChainStaysLinkedUnderConcurrentWrites() {
        IntStream.range(0, 40).parallel().forEach(
                i -> audit.record(Actor.SYSTEM, EventType.CREDENTIAL_EXPIRED, "TEST", "t" + i));

        String previous = "0".repeat(64);
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM audit_event ORDER BY id");
        assertThat(rows).hasSizeGreaterThanOrEqualTo(40);
        for (Map<String, Object> row : rows) {
            Object at = row.get("occurred_at");
            Instant occurredAt = (at instanceof Timestamp t ? t.toLocalDateTime() : (LocalDateTime) at)
                    .toInstant(ZoneOffset.UTC);
            String actorId = (String) row.get("actor_id");
            assertThat(row.get("previous_hash")).isEqualTo(previous);
            previous = AuditHash.compute(occurredAt, actorId == null ? null : UUID.fromString(actorId),
                    (String) row.get("actor_role"), (String) row.get("event_type"),
                    (String) row.get("target_type"), (String) row.get("target_id"),
                    (String) row.get("details"), previous);
            assertThat(row.get("hash")).isEqualTo(previous);
        }
    }

    private int register(Map<String, String> form) {
        return call(HttpMethod.POST, "/api/auth/register-verifier", null, form).getStatusCode().value();
    }

    private int status(String token) {
        return call(HttpMethod.GET, "/api/dashboard", token, null).getStatusCode().value();
    }

    private void setOrganisationStatus(String status) {
        jdbc.update("UPDATE issuer_organisation o JOIN issuer_staff s ON s.organisation_id = o.id "
                + "JOIN app_user u ON u.id = s.user_id SET o.organisation_status = ? "
                + "WHERE u.email = 'staff02@example.test'", status);
    }
}
