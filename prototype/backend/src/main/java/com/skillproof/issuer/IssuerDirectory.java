package com.skillproof.issuer;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Read access to staff membership of issuer organisations. */
@Component
public class IssuerDirectory {
    public record Membership(UUID organisationId, String organisationName, boolean approved) {
    }

    private final JdbcTemplate jdbc;

    public IssuerDirectory(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Membership> membershipOf(UUID staffId) {
        return jdbc.query("SELECT o.id, o.name, o.organisation_status FROM issuer_staff s "
                        + "JOIN issuer_organisation o ON o.id = s.organisation_id WHERE s.user_id = ?",
                (rs, n) -> new Membership(UUID.fromString(rs.getString("id")), rs.getString("name"),
                        "APPROVED".equals(rs.getString("organisation_status"))),
                staffId.toString()).stream().findFirst();
    }
}
