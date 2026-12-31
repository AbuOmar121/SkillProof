package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

/** Every row of Table 4-6 (access) and Table 4-7 (result), and the consent rules. */
class ConsentVerificationTest extends IntegrationTest {

    record Share(String id, String code, String credential) {
    }

    @Test
    void validCredentialReturnsOnlyConsentedFields() {
        Share share = share(credential("learner01", "2028-01-01"));
        var response = verify("verifier01", share.id(), share.credential());
        assertThat(response.getBody()).containsEntry("result", "VALID");
        assertThat((Map<String, Object>) response.getBody().get("details")).containsOnlyKeys(
                "learner", "competency", "level", "issuer", "validFrom", "validUntil");
        assertThat(share.code()).matches("[A-HJ-NP-Z2-9]{12}");
    }

    @Test
    void pastValidityIsExpiredAndRevocationComesFirst() {
        Share share = share(credential("learner01", "2025-12-31"));
        assertThat(verify("verifier01", share.id(), share.credential()).getBody())
                .containsEntry("result", "EXPIRED");
        revoke(share.credential());
        assertThat(verify("verifier01", share.id(), share.credential()).getBody())
                .containsEntry("result", "REVOKED");
    }

    @Test
    void alteredRecordOrSuspendedIssuerIsUnverifiedWithoutDetails() {
        Share altered = share(credential("learner01", "2028-01-01"));
        jdbc.update("UPDATE credential SET valid_until = '2035-01-01' WHERE id = ?", altered.credential());
        assertUnverified(verify("verifier01", altered.id(), altered.credential()));

        Share share = share(credential("learner01", "2028-01-01"));
        setComputing("SUSPENDED");
        try {
            assertUnverified(verify("verifier01", share.id(), share.credential()));
        } finally {
            setComputing("APPROVED");
        }
    }

    @Test
    void identifiersOutsideTheShareAllLookTheSame() {
        Share share = share(credential("learner01", "2028-01-01"));
        String unshared = credential("learner01", "2028-01-01");
        int denied = auditCount("ACCESS_DENIED");
        for (String identifier : List.of(unshared, UUID.randomUUID().toString(), "not-an-id")) {
            assertUnverified(verify("verifier01", share.id(), identifier));
        }
        assertThat(auditCount("ACCESS_DENIED")).isEqualTo(denied + 3);
    }

    @Test
    void anotherVerifierAndUnknownGrantsAreDenied() {
        Share share = share(credential("learner01", "2028-01-01"));
        assertDenied(verify("verifier02", share.id(), share.credential()));
        assertDenied(open("verifier02", share.code()));
        assertDenied(verify("verifier01", UUID.randomUUID().toString(), share.credential()));
    }

    @Test
    void listedSharesCarryTheCodeAndOpeningIsAudited() {
        Share share = share(credential("learner01", "2028-01-01"));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenFor("verifier01"));
        List<Map<String, Object>> listed = http.exchange("/api/shares", HttpMethod.GET, new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<Map<String, Object>>>() { }).getBody();
        assertThat(listed).anySatisfy(g -> assertThat(g).containsEntry("shareCode", share.code()));
        int before = auditCount("SHARE_ACCESSED");
        open("verifier01", share.code());
        assertThat(auditCount("SHARE_ACCESSED")).isEqualTo(before + 1);
    }

    @Test
    void withdrawalTakesEffectImmediately() {
        Share share = share(credential("learner01", "2028-01-01"));
        assertThat(open("verifier01", share.code()).getStatusCode().value()).isEqualTo(200);
        assertThat(status("learner02", "/api/shares/" + share.id() + "/withdraw")).isEqualTo(403);
        assertThat(status("learner01", "/api/shares/" + share.id() + "/withdraw")).isEqualTo(204);
        assertThat(status("learner01", "/api/shares/" + share.id() + "/withdraw")).isEqualTo(409);
        assertDenied(verify("verifier01", share.id(), share.credential()));
        assertDenied(open("verifier01", share.code()));
    }

    @Test
    void endedGrantIsDeniedAndMarkedExpired() {
        Share share = share(credential("learner01", "2028-01-01"));
        jdbc.update("UPDATE share_grant SET end_date = '2025-01-01' WHERE id = ?", share.id());
        int expired = auditCount("CONSENT_EXPIRED");
        assertDenied(verify("verifier01", share.id(), share.credential()));
        assertDenied(verify("verifier01", share.id(), share.credential()));
        assertThat(jdbc.queryForObject("SELECT grant_status FROM share_grant WHERE id = ?", String.class,
                share.id())).isEqualTo("EXPIRED");
        assertThat(auditCount("CONSENT_EXPIRED")).isEqualTo(expired + 1);
    }

    @Test
    void consentIsRequiredAndReviewCreatesNothing() {
        String learner = tokenFor("learner01");
        var request = request(credential("learner01", "2028-01-01"));
        int before = grantCount();
        assertThat(post(learner, "/api/shares/review", request)).isEqualTo(200);
        request.put("consent", false);
        assertThat(post(learner, "/api/shares", request)).isEqualTo(400);
        assertThat(grantCount()).isEqualTo(before);
    }

    @Test
    void invalidSharesAreRefused() {
        String learner = tokenFor("learner01");
        String own = credential("learner01", "2028-01-01");
        var shortPurpose = request(own);
        shortPurpose.put("purpose", "job");
        var tooLong = request(own);
        tooLong.put("endDate", LocalDate.now(ZoneOffset.UTC).plusDays(366).toString());
        String revoked = credential("learner01", "2028-01-01");
        revoke(revoked);
        for (var bad : List.of(shortPurpose, tooLong, request(revoked))) {
            assertThat(post(learner, "/api/shares", bad)).isEqualTo(400);
        }
        assertThat(post(learner, "/api/shares", request(credential("learner02", "2028-01-01")))).isEqualTo(403);
        assertThat(post(tokenFor("verifier01"), "/api/shares", request(own))).isEqualTo(403);
    }

    private Map<String, Object> request(String credentialId) {
        var request = new HashMap<String, Object>();
        request.put("credentialIds", List.of(credentialId));
        request.put("verifierId", id("verifier01"));
        request.put("purpose", "Application for a developer post");
        request.put("consent", true);
        return request;
    }

    private Share share(String credentialId) {
        var response = call(HttpMethod.POST, "/api/shares", tokenFor("learner01"), request(credentialId));
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        return new Share((String) response.getBody().get("id"), (String) response.getBody().get("shareCode"),
                credentialId);
    }

    private String credential(String learner, String validUntil) {
        Map<String, Object> ids = jdbc.queryForMap("SELECT k.id AS competency, l.id AS level FROM competency k "
                + "JOIN attainment_level l ON l.competency_id = k.id "
                + "WHERE k.title = 'Database Design' AND l.level_rank = 1");
        var response = call(HttpMethod.POST, "/api/credentials", tokenFor("staff01"), Map.of(
                "learnerId", id(learner), "competencyId", ids.get("competency"), "levelId", ids.get("level"),
                "validFrom", "2025-01-01", "validUntil", validUntil,
                "evidence", List.of(Map.of("type", "Project", "title", "t", "description", "d",
                        "date", "2025-01-01", "assessor", "a"))));
        return (String) response.getBody().get("id");
    }

    private ResponseEntity<Map> verify(String verifier, String grantId, String identifier) {
        return call(HttpMethod.POST, "/api/verification/checks", tokenFor(verifier),
                Map.of("grantId", grantId, "identifier", identifier));
    }

    private ResponseEntity<Map> open(String verifier, String code) {
        return call(HttpMethod.GET, "/api/verification/shares/" + code, tokenFor(verifier), null);
    }

    private void assertUnverified(ResponseEntity<Map> response) {
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).containsEntry("result", "UNVERIFIED").containsEntry("details", null);
    }

    private void assertDenied(ResponseEntity<Map> response) {
        assertThat(response.getStatusCode().value()).isEqualTo(403);
        assertThat(response.getBody()).containsOnlyKeys("message");
    }

    private void revoke(String credentialId) {
        jdbc.update("UPDATE credential SET lifecycle_state = 'REVOKED', revocation_reason = 'ISSUED_IN_ERROR', "
                + "revoked_at = NOW(), revoked_by = issued_by WHERE id = ?", credentialId);
    }

    private void setComputing(String status) {
        jdbc.update("UPDATE issuer_organisation SET organisation_status = ? WHERE name LIKE 'Computing%'", status);
    }

    private String id(String account) {
        return jdbc.queryForObject("SELECT id FROM app_user WHERE email = ?", String.class,
                account + "@example.test");
    }

    private int post(String token, String path, Object body) {
        return call(HttpMethod.POST, path, token, body).getStatusCode().value();
    }

    private int status(String account, String path) {
        return call(HttpMethod.POST, path, tokenFor(account), null).getStatusCode().value();
    }

    private int grantCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM share_grant", Integer.class);
    }
}
