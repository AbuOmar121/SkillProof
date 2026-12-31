package com.skillproof.credential;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Read models for credential lists and details. Callers check access before returning them. */
@Component
public class CredentialViews {
    public record Summary(UUID id, String learner, String competency, String issuer, String level,
            LocalDate issuedOn, LocalDate validFrom, LocalDate validUntil, String state) {
    }

    public record EvidenceSummary(String type, String title, LocalDate date, String assessor) {
    }

    private static final String SELECT = "SELECT c.id, u.full_name, k.title, o.name, l.name AS level_name, "
            + "c.issued_at, c.valid_from, c.valid_until, c.lifecycle_state FROM credential c "
            + "JOIN app_user u ON u.id = c.learner_id "
            + "JOIN competency k ON k.id = c.competency_id "
            + "JOIN attainment_level l ON l.id = c.level_id "
            + "JOIN issuer_organisation o ON o.id = c.organisation_id ";

    private final JdbcTemplate jdbc;

    public CredentialViews(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Summary> ofLearner(UUID learnerId) {
        return jdbc.query(SELECT + "WHERE c.learner_id = ? ORDER BY c.issued_at DESC",
                CredentialViews::summary, learnerId.toString());
    }

    public List<Summary> ofOrganisation(UUID organisationId) {
        return jdbc.query(SELECT + "WHERE c.organisation_id = ? ORDER BY c.issued_at DESC",
                CredentialViews::summary, organisationId.toString());
    }

    public Optional<Summary> byId(UUID id) {
        return jdbc.query(SELECT + "WHERE c.id = ?", CredentialViews::summary, id.toString())
                .stream().findFirst();
    }

    /**
     * A JSON view inspired by the W3C Verifiable Credentials Data Model 2.0 (FR-17). It is not
     * signed and no compliance is claimed.
     */
    public Map<String, Object> json(Summary c) {
        Map<String, Object> ids = jdbc.queryForMap(
                "SELECT organisation_id, learner_id FROM credential WHERE id = ?", c.id().toString());
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("@context", List.of("https://www.w3.org/ns/credentials/v2"));
        json.put("id", "urn:uuid:" + c.id());
        json.put("type", List.of("VerifiableCredential", "SkillProofMicroCredential"));
        json.put("issuer", Map.of("id", "urn:uuid:" + ids.get("organisation_id"), "name", c.issuer()));
        json.put("validFrom", c.validFrom() + "T00:00:00Z");
        if (c.validUntil() != null) {
            json.put("validUntil", c.validUntil() + "T23:59:59Z");
        }
        json.put("credentialSubject", Map.of("id", "urn:uuid:" + ids.get("learner_id"), "name", c.learner(),
                "competency", c.competency(), "attainmentLevel", c.level()));
        json.put("credentialStatus", Map.of("type", "SkillProofStatus", "status", c.state()));
        return json;
    }

    public String competencyDescription(UUID credentialId) {
        return jdbc.queryForObject("SELECT k.description FROM competency k "
                + "JOIN credential c ON c.competency_id = k.id WHERE c.id = ?", String.class,
                credentialId.toString());
    }

    public List<EvidenceSummary> evidence(UUID credentialId) {
        return jdbc.query("SELECT type, title, evidence_date, assessor FROM evidence "
                        + "WHERE credential_id = ? ORDER BY evidence_date, title",
                (rs, n) -> new EvidenceSummary(rs.getString("type"), rs.getString("title"),
                        rs.getObject("evidence_date", LocalDate.class), rs.getString("assessor")),
                credentialId.toString());
    }

    private static Summary summary(ResultSet rs, int row) throws SQLException {
        LocalDate until = rs.getObject("valid_until", LocalDate.class);
        String state = rs.getString("lifecycle_state");
        // Show expiry from the date, without waiting for the daily job.
        if ("ACTIVE".equals(state) && until != null && until.isBefore(LocalDate.now(ZoneOffset.UTC))) {
            state = "EXPIRED";
        }
        return new Summary(UUID.fromString(rs.getString("id")), rs.getString("full_name"),
                rs.getString("title"), rs.getString("name"), rs.getString("level_name"),
                rs.getObject("issued_at", java.time.LocalDateTime.class).toLocalDate(),
                rs.getObject("valid_from", LocalDate.class), until, state);
    }
}
