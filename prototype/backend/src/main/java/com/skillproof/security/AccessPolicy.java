package com.skillproof.security;

import com.skillproof.audit.AuditRecorder;
import com.skillproof.issuer.IssuerDirectory;
import com.skillproof.issuer.IssuerDirectory.Membership;
import com.skillproof.web.ApiException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** The single place for ownership checks. Every refusal is audited. */
@Component
public class AccessPolicy {
    private final IssuerDirectory issuers;
    private final AuditRecorder audit;

    public AccessPolicy(IssuerDirectory issuers, AuditRecorder audit) {
        this.issuers = issuers;
        this.audit = audit;
    }

    /** The organisation of the signed-in staff member, which must be approved. */
    public Membership requireApprovedOrganisation() {
        Membership membership = issuers.membershipOf(CurrentUser.id()).orElse(null);
        if (membership == null || !membership.approved()) {
            throw deny("ISSUER_ORGANISATION", membership == null ? "none" : membership.organisationId().toString());
        }
        return membership;
    }

    public void requireSameOrganisation(Membership membership, UUID organisationId, String type, UUID id) {
        if (!membership.organisationId().equals(organisationId)) {
            throw deny(type, id.toString());
        }
    }

    public void requireOwner(UUID learnerId, String type, UUID id) {
        if (!CurrentUser.id().equals(learnerId)) {
            throw deny(type, id.toString());
        }
    }

    /** Records the refusal and returns the exception to throw. */
    public ApiException deny(String type, String id) {
        audit.recordDenial(type, id);
        return new ApiException(HttpStatus.FORBIDDEN, "Access denied");
    }
}
