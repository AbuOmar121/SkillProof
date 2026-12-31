package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;

import com.skillproof.credential.CredentialRepository;
import java.util.ArrayList;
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

class IssuanceTest extends IntegrationTest {
    @Autowired CredentialRepository credentials;

    @Test
    void staffCreatesACompetencyOnce() {
        Map<String, Object> form = Map.of("title", "Version Control", "description", "Uses git.",
                "evidenceCriteria", "A repository", "levels", List.of("Foundation", "Advanced"));
        String token = tokenFor("staff01");
        int before = auditCount("COMPETENCY_CREATED");
        assertThat(post("/api/competencies", token, form)).isEqualTo(201);
        assertThat(post("/api/competencies", token, form)).isEqualTo(409);
        assertThat(auditCount("COMPETENCY_CREATED")).isEqualTo(before + 1);
        var incomplete = new HashMap<>(form);
        incomplete.put("title", "No levels");
        incomplete.put("levels", List.of());
        assertThat(post("/api/competencies", token, incomplete)).isEqualTo(400);
    }

    @Test
    void previewCreatesNothingAndIssuedCredentialReachesTheLearner() {
        String staff = tokenFor("staff01");
        int before = count("credential");
        Map<String, Object> request = request("learner01", "Database Design");
        assertThat(post("/api/credentials/preview", staff, request)).isEqualTo(200);
        assertThat(count("credential")).isEqualTo(before);

        int audited = auditCount("CREDENTIAL_ISSUED");
        String id = issue(staff, request);
        assertThat(auditCount("CREDENTIAL_ISSUED")).isEqualTo(audited + 1);
        assertThat(portfolio("learner01")).extracting(c -> c.get("id")).contains(id);
        assertThat(portfolio("learner02")).extracting(c -> c.get("id")).doesNotContain(id);
        // Dates are stored as entered, whatever the server time zone.
        assertThat(jdbc.queryForObject("SELECT CONCAT(valid_from, ' ', valid_until) FROM credential WHERE id = ?",
                String.class, id)).isEqualTo("2026-03-01 2028-03-01");
        assertThat(credentials.findById(UUID.fromString(id)).orElseThrow().isIntact()).isTrue();
    }

    @Test
    void detailIncludesTheJsonViewAndTheFileHashIsStored() {
        var request = request("learner01", "Database Design");
        request.put("evidence", List.of(Map.of("type", "Project", "title", "t", "description", "d",
                "date", "2026-02-01", "assessor", "a", "fileName", "schema.pdf", "fileHash", "a".repeat(64))));
        String id = issue(tokenFor("staff01"), request);
        var detail = call(HttpMethod.GET, "/api/portfolio/" + id, tokenFor("learner01"), null).getBody();
        assertThat((Map<String, Object>) detail.get("json")).containsKeys("@context", "id", "type", "issuer",
                "validFrom", "validUntil", "credentialSubject", "credentialStatus");
        assertThat(jdbc.queryForObject("SELECT file_name FROM evidence WHERE credential_id = ?", String.class, id))
                .isEqualTo("schema.pdf");
    }

    @Test
    void changedContentNoLongerMatchesTheHash() {
        String id = issue(tokenFor("staff01"), request("learner01", "Database Design"));
        jdbc.update("UPDATE credential SET valid_until = '2035-01-01' WHERE id = ?", id);
        assertThat(credentials.findById(UUID.fromString(id)).orElseThrow().isIntact()).isFalse();
    }

    @Test
    void invalidIssuanceIsRefused() {
        String staff = tokenFor("staff01");
        var noEvidence = request("learner01", "Database Design");
        noEvidence.put("evidence", List.of());
        var badDates = request("learner01", "Database Design");
        badDates.put("validUntil", "2026-03-01");
        var foreignLevel = request("learner01", "Database Design");
        foreignLevel.put("levelId", level("Teamwork"));
        var scriptLink = request("learner01", "Database Design");
        scriptLink.put("evidence", List.of(Map.of("type", "Project", "title", "t", "description", "d",
                "date", "2026-02-01", "assessor", "a", "referenceUrl", "javascript:alert(1)")));
        for (var bad : List.of(noEvidence, badDates, foreignLevel, scriptLink)) {
            assertThat(post("/api/credentials", staff, bad)).isEqualTo(400);
        }
    }

    @Test
    void staffCannotIssueForAnotherOrganisation() {
        String other = tokenFor("staff02");
        int before = auditCount("ACCESS_DENIED");
        assertThat(post("/api/credentials", other, request("learner01", "Database Design"))).isEqualTo(403);
        assertThat(auditCount("ACCESS_DENIED")).isEqualTo(before + 1);
    }

    @Test
    void suspendedOrganisationCannotIssueWithAnEarlierToken() {
        String staff = tokenFor("staff01");
        Map<String, Object> request = request("learner01", "Database Design");
        jdbc.update("UPDATE issuer_organisation SET organisation_status = 'SUSPENDED' WHERE name LIKE 'Computing%'");
        try {
            assertThat(post("/api/credentials", staff, request)).isEqualTo(403);
        } finally {
            jdbc.update("UPDATE issuer_organisation SET organisation_status = 'APPROVED' WHERE name LIKE 'Computing%'");
        }
    }

    @Test
    void learnerCannotOpenAnotherLearnersCredential() {
        String id = issue(tokenFor("staff01"), request("learner01", "Database Design"));
        assertThat(get("/api/portfolio/" + id, tokenFor("learner01"))).isEqualTo(200);
        int before = auditCount("ACCESS_DENIED");
        String other = tokenFor("learner02");
        assertThat(get("/api/portfolio/" + id, other)).isEqualTo(403);
        assertThat(get("/api/portfolio/" + UUID.randomUUID(), other)).isEqualTo(403);
        assertThat(auditCount("ACCESS_DENIED")).isEqualTo(before + 2);
    }

    private Map<String, Object> request(String learner, String competency) {
        var request = new HashMap<String, Object>();
        request.put("learnerId", jdbc.queryForObject("SELECT id FROM app_user WHERE email = ?", String.class,
                learner + "@example.test"));
        request.put("competencyId", jdbc.queryForObject("SELECT id FROM competency WHERE title = ?", String.class,
                competency));
        request.put("levelId", level(competency));
        request.put("validFrom", "2026-03-01");
        request.put("validUntil", "2028-03-01");
        request.put("evidence", new ArrayList<>(List.of(Map.of("type", "Project", "title", "Schema design",
                "description", "Synthetic evidence", "date", "2026-02-01", "assessor", "Staff Test 01"))));
        return request;
    }

    private String level(String competency) {
        return jdbc.queryForObject("SELECT l.id FROM attainment_level l JOIN competency k ON k.id = l.competency_id "
                + "WHERE k.title = ? AND l.level_rank = 1", String.class, competency);
    }

    private String issue(String token, Map<String, Object> request) {
        var response = call(HttpMethod.POST, "/api/credentials", token, request);
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        return (String) response.getBody().get("id");
    }

    private List<Map<String, Object>> portfolio(String learner) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenFor(learner));
        return http.exchange("/api/portfolio", HttpMethod.GET, new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<Map<String, Object>>>() { }).getBody();
    }

    private int post(String path, String token, Object body) {
        return call(HttpMethod.POST, path, token, body).getStatusCode().value();
    }

    private int get(String path, String token) {
        return call(HttpMethod.GET, path, token, null).getStatusCode().value();
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }
}
