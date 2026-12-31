package com.skillproof.consent;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "share_grant")
public class ShareGrant {
    @Id
    private UUID id;
    private UUID learnerId;
    private UUID verifierId;
    private String purpose;
    private String shareCode;
    private Instant consentedAt;
    private LocalDate endDate;
    private String grantStatus;
    private Instant withdrawnAt;

    protected ShareGrant() {
    }

    ShareGrant(UUID learnerId, UUID verifierId, String purpose, String shareCode, LocalDate endDate) {
        this.id = UUID.randomUUID();
        this.learnerId = learnerId;
        this.verifierId = verifierId;
        this.purpose = purpose;
        this.shareCode = shareCode;
        this.consentedAt = Instant.now();
        this.endDate = endDate;
        this.grantStatus = "ACTIVE";
    }

    public UUID getId() {
        return id;
    }

    public UUID getLearnerId() {
        return learnerId;
    }

    public UUID getVerifierId() {
        return verifierId;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return "ACTIVE".equals(grantStatus);
    }

    /** The end date itself is still inside the grant. */
    public boolean hasEnded(LocalDate today) {
        return endDate.isBefore(today);
    }

    public void withdraw() {
        grantStatus = "WITHDRAWN";
        withdrawnAt = Instant.now();
    }

    public void expire() {
        grantStatus = "EXPIRED";
    }
}
