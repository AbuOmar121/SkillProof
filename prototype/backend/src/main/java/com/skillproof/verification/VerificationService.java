package com.skillproof.verification;

import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.EventType;
import com.skillproof.consent.ShareGrant;
import com.skillproof.consent.ShareGrantRepository;
import com.skillproof.consent.ShareViews;
import com.skillproof.credential.Credential;
import com.skillproof.credential.CredentialRepository;
import com.skillproof.credential.CredentialViews;
import com.skillproof.security.AccessPolicy;
import com.skillproof.security.CurrentUser;
import com.skillproof.web.ApiException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('VERIFIER')")
public class VerificationService {
    private static final Pattern SHARE_CODE = Pattern.compile("[A-HJ-NP-Z2-9]{12}");

    public record SharedCredentials(UUID grantId, String purpose, LocalDate endDate,
            List<ShareViews.SharedCredential> credentials) {
    }

    /** Exactly the consented fields (FR-32): no evidence, ids or other credentials. */
    public record Details(String learner, String competency, String level, String issuer, LocalDate validFrom,
            LocalDate validUntil) {
    }

    public record Response(VerificationResult result, Instant checkedAt, Details details) {
    }

    private final ShareGrantRepository grants;
    private final ShareViews shares;
    private final CredentialRepository credentials;
    private final CredentialViews credentialViews;
    private final AccessPolicy access;
    private final AuditRecorder audit;
    private final JdbcTemplate jdbc;

    public VerificationService(ShareGrantRepository grants, ShareViews shares, CredentialRepository credentials,
            CredentialViews credentialViews, AccessPolicy access, AuditRecorder audit, JdbcTemplate jdbc) {
        this.grants = grants;
        this.shares = shares;
        this.credentials = credentials;
        this.credentialViews = credentialViews;
        this.access = access;
        this.audit = audit;
        this.jdbc = jdbc;
    }

    // A refusal must not undo the expiry of a grant that was found to have ended.
    @Transactional(noRollbackFor = ApiException.class)
    public SharedCredentials openShare(String shareCode) {
        String code = shareCode.strip().toUpperCase(Locale.ROOT);
        if (!SHARE_CODE.matcher(code).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid share code");
        }
        ShareGrant found = grants.findByShareCode(code)
                .orElseThrow(() -> access.deny("SHARE_CODE", code));
        ShareGrant grant = requireUsableGrant(found.getId());
        audit.record(EventType.SHARE_ACCESSED, "SHARE_GRANT", grant.getId().toString());
        return new SharedCredentials(grant.getId(), grant.getPurpose(), grant.getEndDate(),
                shares.credentials(grant.getId()));
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Response verifyCredential(UUID grantId, String identifier) {
        ShareGrant grant = requireUsableGrant(grantId);
        String submitted = identifier.strip();
        UUID credentialId = shares.credentials(grantId).stream()
                .map(ShareViews.SharedCredential::id)
                .filter(id -> id.toString().equalsIgnoreCase(submitted))
                .findFirst().orElse(null);

        VerificationResult result = VerificationResult.UNVERIFIED;
        Details details = null;
        if (credentialId == null) {
            // Outside the share: the same answer whether or not the credential exists, and no data read.
            audit.record(EventType.ACCESS_DENIED, "CREDENTIAL", submitted);
        } else {
            Credential credential = credentials.findById(credentialId).orElseThrow();
            result = VerificationResult.of(credential.isIntact(), issuerApproved(credential),
                    credential.isRevoked(), credential.getValidUntil() != null
                            && credential.getValidUntil().isBefore(today()));
            if (result != VerificationResult.UNVERIFIED) {
                var view = credentialViews.byId(credentialId).orElseThrow();
                details = new Details(view.learner(), view.competency(), view.level(), view.issuer(),
                        view.validFrom(), view.validUntil());
            }
        }
        Instant now = Instant.now();
        String recordId = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO verification_record (id, verifier_id, grant_id, credential_id, "
                        + "submitted_identifier, result, checked_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                recordId, CurrentUser.id().toString(), grant.getId().toString(),
                credentialId == null ? null : credentialId.toString(), submitted, result.name(),
                LocalDateTime.ofInstant(now, ZoneOffset.UTC));
        audit.record(EventType.VERIFICATION_PERFORMED, "VERIFICATION", recordId);
        return new Response(result, now, details);
    }

    /** Table 4-6: runs before any credential data is read. */
    private ShareGrant requireUsableGrant(UUID grantId) {
        ShareGrant grant = grants.lockById(grantId)
                .filter(g -> g.getVerifierId().equals(CurrentUser.id()))
                .orElseThrow(() -> access.deny("SHARE_GRANT", grantId.toString()));
        if (grant.isActive() && !grant.hasEnded(today())) {
            return grant;
        }
        if (grant.isActive()) {
            grant.expire();
            audit.record(EventType.CONSENT_EXPIRED, "SHARE_GRANT", grantId.toString());
        }
        // Recorded in this transaction, which already holds the audit chain lock after an expiry.
        audit.record(EventType.ACCESS_DENIED, "SHARE_GRANT", grantId.toString());
        throw new ApiException(HttpStatus.FORBIDDEN, "Access denied – no active consent");
    }

    private boolean issuerApproved(Credential credential) {
        return "APPROVED".equals(jdbc.queryForObject(
                "SELECT organisation_status FROM issuer_organisation WHERE id = ?", String.class,
                credential.getOrganisationId().toString()));
    }

    private static LocalDate today() {
        return LocalDate.now(ZoneOffset.UTC);
    }
}
