package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;

import com.skillproof.credential.CredentialRepository;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

class RevocationHistoryTest extends IntegrationTest {
    @Autowired CredentialRepository credentials;

    @Test
    void revocationNeedsAReasonAndCannotBeRepeated() {
        String staff = tokenFor("staff01");
        String id = issue(staff);
        assertThat(revoke(staff, id, null, null)).isEqualTo(400);
        assertThat(revoke(staff, id, "OTHER", " ")).isEqualTo(400);
        int audited = auditCount("CREDENTIAL_REVOKED");
        assertThat(revoke(staff, id, "MISCONDUCT", null)).isEqualTo(204);
        assertThat(revoke(staff, id, "MISCONDUCT", null)).isEqualTo(409);
        assertThat(auditCount("CREDENTIAL_REVOKED")).isEqualTo(audited + 1);
        assertThat(credentials.findById(UUID.fromString(id)).orElseThrow().isIntact()).isTrue();
    }

    @Test
    void anotherOrganisationCannotRevoke() {
        String id = issue(tokenFor("staff01"));
        int denied = auditCount("ACCESS_DENIED");
        assertThat(revoke(tokenFor("staff02"), id, "MISCONDUCT", null)).isEqualTo(403);
        assertThat(revoke(tokenFor("staff02"), UUID.randomUUID().toString(), "MISCONDUCT", null)).isEqualTo(403);
        assertThat(auditCount("ACCESS_DENIED")).isEqualTo(denied + 2);
    }

    @Test
    void laterChecksReturnRevoked() {
        String staff = tokenFor("staff01");
        String id = issue(staff);
        var grant = call(HttpMethod.POST, "/api/shares", tokenFor("learner01"), Map.of("credentialIds", List.of(id),
                "verifierId", userId("verifier01"), "purpose", "Application for a developer post", "consent", true));
        Map<String, Object> check = Map.of("grantId", grant.getBody().get("id"), "identifier", id);
        String verifier = tokenFor("verifier01");
        assertThat(call(HttpMethod.POST, "/api/verification/checks", verifier, check).getBody())
                .containsEntry("result", "VALID");
        revoke(staff, id, "ISSUED_IN_ERROR", null);
        assertThat(call(HttpMethod.POST, "/api/verification/checks", verifier, check).getBody())
                .containsEntry("result", "REVOKED");
        assertThat(call(HttpMethod.GET, "/api/portfolio/" + id, tokenFor("learner01"), null).getBody()
                .get("history").toString()).contains("revoked: Issued in error");
    }

    @Test
    void validFromCannotBeInTheFuture() {
        var request = request();
        request.put("validFrom", LocalDate.now(ZoneOffset.UTC).plusDays(1).toString());
        assertThat(call(HttpMethod.POST, "/api/credentials", tokenFor("staff01"), request)
                .getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void eachRoleSeesOnlyItsOwnHistory() {
        String id = issue(tokenFor("staff01"));
        // Another learner tries to open it: a denial that concerns this credential.
        call(HttpMethod.GET, "/api/portfolio/" + id, tokenFor("learner02"), null);

        assertThat(history("admin01", "")).extracting(e -> e.get("action"))
                .contains("USER_LOGIN", "CREDENTIAL_ISSUED", "ACCESS_DENIED");
        assertThat(history("staff01", "?action=CREDENTIAL_ISSUED")).isNotEmpty();
        assertThat(history("staff02", "?action=CREDENTIAL_ISSUED")).isEmpty();
        assertThat(history("staff01", "")).extracting(e -> e.get("action")).doesNotContain("USER_LOGIN");
        // A learner sees one issue event for each of their own credentials, and no others.
        assertThat(history("learner02", "?action=CREDENTIAL_ISSUED")).hasSize(jdbc.queryForObject(
                "SELECT COUNT(*) FROM credential WHERE learner_id = ?", Integer.class, userId("learner02")));
        assertThat(history("learner01", "?action=CREDENTIAL_ISSUED")).hasSize(jdbc.queryForObject(
                "SELECT COUNT(*) FROM credential WHERE learner_id = ?", Integer.class, userId("learner01")));
        assertThat(history("learner01", "?action=ACCESS_DENIED")).isNotEmpty()
                .allSatisfy(e -> assertThat(e.get("actor")).isIn("LEARNER", "VERIFIER", "ISSUER_STAFF"));
        assertThat(call(HttpMethod.GET, "/api/history", tokenFor("verifier01"), null)
                .getStatusCode().value()).isEqualTo(403);
    }

    private List<Map<String, Object>> history(String account, String query) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenFor(account));
        return http.exchange("/api/history" + query, HttpMethod.GET, new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<Map<String, Object>>>() { }).getBody();
    }

    private Map<String, Object> request() {
        Map<String, Object> ids = jdbc.queryForMap("SELECT k.id AS competency, l.id AS level FROM competency k "
                + "JOIN attainment_level l ON l.competency_id = k.id "
                + "WHERE k.title = 'Database Design' AND l.level_rank = 1");
        return new HashMap<>(Map.of("learnerId", userId("learner01"), "competencyId", ids.get("competency"),
                "levelId", ids.get("level"), "validFrom", "2026-01-01",
                "evidence", List.of(Map.of("type", "Project", "title", "t", "description", "d",
                        "date", "2026-01-01", "assessor", "a"))));
    }

    private String issue(String staff) {
        return (String) call(HttpMethod.POST, "/api/credentials", staff, request()).getBody().get("id");
    }

    private int revoke(String token, String id, String reason, String comment) {
        var body = new HashMap<String, Object>();
        body.put("reason", reason);
        body.put("comment", comment);
        return call(HttpMethod.POST, "/api/credentials/" + id + "/revocation", token, body).getStatusCode().value();
    }

    private String userId(String account) {
        return jdbc.queryForObject("SELECT id FROM app_user WHERE email = ?", String.class,
                account + "@example.test");
    }
}
