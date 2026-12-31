package com.skillproof.credential;

import com.skillproof.audit.AuditHash;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "credential")
public class Credential {
    @Id
    private UUID id;
    private UUID learnerId;
    private UUID competencyId;
    private UUID levelId;
    private UUID organisationId;
    private UUID issuedBy;
    private Instant issuedAt;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private String lifecycleState;
    private String integrityHash;
    private UUID replacesId;
    private String revocationReason;
    private String revocationComment;
    private Instant revokedAt;
    private UUID revokedBy;

    protected Credential() {
    }

    Credential(UUID learnerId, UUID competencyId, UUID levelId, UUID organisationId, UUID issuedBy,
            LocalDate validFrom, LocalDate validUntil) {
        this.id = UUID.randomUUID();
        this.learnerId = learnerId;
        this.competencyId = competencyId;
        this.levelId = levelId;
        this.organisationId = organisationId;
        this.issuedBy = issuedBy;
        this.issuedAt = Instant.now();
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.lifecycleState = "ACTIVE";
        this.integrityHash = AuditHash.sha256(canonicalContent());
    }

    /**
     * The content fixed at issuance, in a fixed order. Lifecycle state and revocation data are left
     * out, so revoking or expiring a credential does not change its hash. The competency id is that
     * of one version, so it covers the version too.
     */
    public String canonicalContent() {
        StringBuilder content = new StringBuilder();
        for (Object field : new Object[] {id, learnerId, competencyId, organisationId, levelId,
                validFrom, validUntil, replacesId}) {
            String value = field == null ? "" : field.toString();
            content.append(value.length()).append(':').append(value);
        }
        return content.toString();
    }

    public boolean isIntact() {
        return AuditHash.sha256(canonicalContent()).equals(integrityHash);
    }

    public UUID getId() {
        return id;
    }

    public UUID getLearnerId() {
        return learnerId;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    /** Cannot be undone: no method sets the state back. */
    void revoke(RevocationReason reason, String comment, UUID actor) {
        lifecycleState = "REVOKED";
        revocationReason = reason.name();
        revocationComment = comment;
        revokedAt = Instant.now();
        revokedBy = actor;
    }

    public String revocationSummary() {
        return revokedAt == null ? null : revokedAt.atOffset(java.time.ZoneOffset.UTC).toLocalDate()
                + " — revoked: " + RevocationReason.valueOf(revocationReason).label();
    }

    public boolean isRevoked() {
        return "REVOKED".equals(lifecycleState);
    }
}
