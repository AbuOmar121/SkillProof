package com.skillproof.consent;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShareViews {
    public record SharedCredential(UUID id, String competency) {
    }

    public record Access(String time, String event) {
    }

    public record Grant(UUID id, String learner, String verifier, String verifierOrganisation, String purpose,
            String shareCode, LocalDate endDate, String status, List<SharedCredential> credentials,
            List<Access> accesses) {
    }

    private static final String SELECT = "SELECT g.id, lu.full_name AS learner, vu.full_name AS verifier, "
            + "v.organisation_name, g.purpose, g.share_code, g.end_date, g.grant_status FROM share_grant g "
            + "JOIN app_user lu ON lu.id = g.learner_id JOIN app_user vu ON vu.id = g.verifier_id "
            + "JOIN verifier v ON v.user_id = g.verifier_id ";

    private final JdbcTemplate jdbc;

    public ShareViews(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Grant> ofLearner(UUID learnerId) {
        return jdbc.query(SELECT + "WHERE g.learner_id = ? ORDER BY g.consented_at DESC",
                (rs, n) -> grant(rs, true), learnerId.toString());
    }

    /** The verifier gets no access history. The code lets a listed share be opened and audited. */
    public List<Grant> addressedTo(UUID verifierId) {
        return jdbc.query(SELECT + "WHERE g.verifier_id = ? ORDER BY g.consented_at DESC",
                (rs, n) -> grant(rs, false), verifierId.toString());
    }

    public List<SharedCredential> credentials(UUID grantId) {
        return jdbc.query("SELECT c.id, k.title FROM share_grant_item i "
                        + "JOIN credential c ON c.id = i.credential_id JOIN competency k ON k.id = c.competency_id "
                        + "WHERE i.grant_id = ? ORDER BY k.title",
                (rs, n) -> new SharedCredential(UUID.fromString(rs.getString("id")), rs.getString("title")),
                grantId.toString());
    }

    private Grant grant(ResultSet rs, boolean forLearner) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        LocalDate end = rs.getObject("end_date", LocalDate.class);
        String status = rs.getString("grant_status");
        if ("ACTIVE".equals(status) && end.isBefore(LocalDate.now(ZoneOffset.UTC))) {
            status = "EXPIRED";
        }
        // A grant that is no longer usable shows the verifier nothing about its credentials.
        List<SharedCredential> shared = forLearner || "ACTIVE".equals(status) ? credentials(id) : List.of();
        return new Grant(id, rs.getString("learner"), rs.getString("verifier"), rs.getString("organisation_name"),
                rs.getString("purpose"), rs.getString("share_code"), end, status, shared,
                forLearner ? accesses(id) : List.of());
    }

    private List<Access> accesses(UUID grantId) {
        return jdbc.query("SELECT occurred_at AS at, 'Share opened' AS event FROM audit_event "
                        + "WHERE event_type = 'SHARE_ACCESSED' AND target_type = 'SHARE_GRANT' AND target_id = ? "
                        + "UNION ALL SELECT checked_at, CONCAT('Checked: ', result) FROM verification_record "
                        + "WHERE grant_id = ? ORDER BY at DESC",
                (rs, n) -> new Access(rs.getObject("at", LocalDateTime.class).toInstant(ZoneOffset.UTC).toString(),
                        rs.getString("event")),
                grantId.toString(), grantId.toString());
    }
}
