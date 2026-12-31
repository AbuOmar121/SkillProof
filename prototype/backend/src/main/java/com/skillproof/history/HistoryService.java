package com.skillproof.history;

import com.skillproof.audit.EventType;
import com.skillproof.security.CurrentUser;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

/** Audit history, limited to what each role may see (FR-42). */
@Service
public class HistoryService {
    private static final int LIMIT = 200;

    public record Entry(long id, String time, String actor, String action, String target) {
    }

    private final JdbcTemplate jdbc;

    public HistoryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ISSUER_STAFF', 'LEARNER')")
    public List<Entry> history(EventType action, LocalDate from, LocalDate to) {
        String role = CurrentUser.actor().role();
        String me = CurrentUser.id().toString();
        boolean admin = "ADMIN".equals(role);

        StringBuilder sql = new StringBuilder("SELECT e.id, e.occurred_at, e.actor_role, e.event_type, "
                + "e.target_type, e.target_id, u.full_name, "
                + "COALESCE(ck.title, k.title, gu.full_name) AS label FROM audit_event e "
                + "LEFT JOIN app_user u ON u.id = e.actor_id "
                + "LEFT JOIN credential c ON e.target_type = 'CREDENTIAL' AND c.id = e.target_id "
                + "LEFT JOIN competency ck ON ck.id = c.competency_id "
                + "LEFT JOIN competency k ON e.target_type = 'COMPETENCY' AND k.id = e.target_id "
                + "LEFT JOIN share_grant g ON e.target_type = 'SHARE_GRANT' AND g.id = e.target_id "
                + "LEFT JOIN app_user gu ON gu.id = g.verifier_id WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if ("ISSUER_STAFF".equals(role)) {
            sql.append(" AND EXISTS (SELECT 1 FROM issuer_staff s WHERE s.user_id = ? "
                    + "AND s.organisation_id = COALESCE(c.organisation_id, k.organisation_id))");
            args.add(me);
        } else if (!admin) {
            sql.append(" AND (c.learner_id = ? OR g.learner_id = ? OR (e.target_type = 'VERIFICATION' AND EXISTS "
                    + "(SELECT 1 FROM verification_record r JOIN share_grant rg ON rg.id = r.grant_id "
                    + "WHERE r.id = e.target_id AND rg.learner_id = ?)))");
            args.addAll(List.of(me, me, me));
        }
        if (action != null) {
            sql.append(" AND e.event_type = ?");
            args.add(action.name());
        }
        if (from != null) {
            sql.append(" AND e.occurred_at >= ?");
            args.add(from.atStartOfDay());
        }
        if (to != null) {
            sql.append(" AND e.occurred_at < ?");
            args.add(to.plusDays(1).atStartOfDay());
        }
        sql.append(" ORDER BY e.id DESC LIMIT ").append(LIMIT);

        return jdbc.query(sql.toString(), (rs, n) -> {
            String type = rs.getString("event_type");
            String name = rs.getString("full_name");
            // Outside the administrator view, a refused request names the role only, not the person.
            boolean hideName = !admin && "ACCESS_DENIED".equals(type);
            String actor = name == null || hideName ? rs.getString("actor_role") : name;
            String label = rs.getString("label");
            String target = rs.getString("target_type") + (label != null ? ": " + label
                    : admin ? ": " + rs.getString("target_id") : "");
            return new Entry(rs.getLong("id"),
                    rs.getObject("occurred_at", LocalDateTime.class).toInstant(ZoneOffset.UTC).toString(),
                    actor, type, target);
        }, args.toArray());
    }
}
