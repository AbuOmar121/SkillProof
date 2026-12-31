package com.skillproof.consent;

import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.EventType;
import com.skillproof.credential.Credential;
import com.skillproof.credential.CredentialRepository;
import com.skillproof.security.AccessPolicy;
import com.skillproof.security.CurrentUser;
import com.skillproof.web.ApiException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsentService {
    public static final List<String> VISIBLE_FIELDS = List.of(
            "Your name", "Competency", "Attainment level", "Issuer", "Validity dates");
    /** No 0/O or 1/I, so a code can be read aloud or typed. */
    static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public record VerifierView(UUID id, String name, String organisation, String email) {
    }

    public record ShareRequest(List<UUID> credentialIds, UUID verifierId, String purpose, LocalDate endDate,
            boolean consent) {
    }

    public record ShareReview(List<String> credentials, String verifier, String purpose, LocalDate endDate,
            List<String> visibleFields) {
    }

    public record NewShare(UUID id, String shareCode) {
    }

    private record Checked(Set<UUID> credentialIds, List<String> competencies, VerifierView verifier,
            String purpose, LocalDate endDate) {
    }

    private final ShareGrantRepository grants;
    private final CredentialRepository credentials;
    private final ShareViews views;
    private final AccessPolicy access;
    private final AuditRecorder audit;
    private final JdbcTemplate jdbc;
    private final SecureRandom random = new SecureRandom();

    public ConsentService(ShareGrantRepository grants, CredentialRepository credentials, ShareViews views,
            AccessPolicy access, AuditRecorder audit, JdbcTemplate jdbc) {
        this.grants = grants;
        this.credentials = credentials;
        this.views = views;
        this.access = access;
        this.audit = audit;
        this.jdbc = jdbc;
    }

    @PreAuthorize("hasRole('LEARNER')")
    public List<VerifierView> findVerifiers(String search) {
        // Wildcards typed by the user are matched literally.
        String like = "%" + search.strip().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return jdbc.query("SELECT u.id, u.full_name, v.organisation_name, u.email FROM verifier v "
                        + "JOIN app_user u ON u.id = v.user_id WHERE u.account_status = 'ACTIVE' "
                        + "AND (u.full_name LIKE ? OR v.organisation_name LIKE ? OR u.email LIKE ?) "
                        + "ORDER BY u.full_name LIMIT 50",
                (rs, n) -> new VerifierView(UUID.fromString(rs.getString("id")), rs.getString("full_name"),
                        rs.getString("organisation_name"), rs.getString("email")),
                like, like, like);
    }

    /** Validates and describes the share without creating anything. */
    @PreAuthorize("hasRole('LEARNER')")
    public ShareReview reviewShare(ShareRequest request) {
        Checked c = check(request);
        return new ShareReview(c.competencies(), c.verifier().name() + " · " + c.verifier().organisation(),
                c.purpose(), c.endDate(), VISIBLE_FIELDS);
    }

    @PreAuthorize("hasRole('LEARNER')")
    @Transactional
    public NewShare grantConsent(ShareRequest request) {
        Checked c = check(request);
        if (!request.consent()) {
            throw invalid("You must give explicit consent");
        }
        String code = newCode();
        ShareGrant grant = grants.saveAndFlush(
                new ShareGrant(CurrentUser.id(), c.verifier().id(), c.purpose(), code, c.endDate()));
        for (UUID credentialId : c.credentialIds()) {
            jdbc.update("INSERT INTO share_grant_item (grant_id, credential_id) VALUES (?, ?)",
                    grant.getId().toString(), credentialId.toString());
        }
        audit.record(EventType.CONSENT_GRANTED, "SHARE_GRANT", grant.getId().toString());
        return new NewShare(grant.getId(), code);
    }

    @PreAuthorize("hasAnyRole('LEARNER', 'VERIFIER')")
    public List<ShareViews.Grant> listShares() {
        return "LEARNER".equals(CurrentUser.actor().role())
                ? views.ofLearner(CurrentUser.id())
                : views.addressedTo(CurrentUser.id());
    }

    @PreAuthorize("hasRole('LEARNER')")
    @Transactional
    public void withdrawConsent(UUID grantId) {
        ShareGrant grant = grants.lockById(grantId)
                .orElseThrow(() -> access.deny("SHARE_GRANT", grantId.toString()));
        access.requireOwner(grant.getLearnerId(), "SHARE_GRANT", grantId);
        if (!grant.isActive() || grant.hasEnded(today())) {
            throw new ApiException(HttpStatus.CONFLICT, "This share is already withdrawn or expired");
        }
        grant.withdraw();
        audit.record(EventType.CONSENT_WITHDRAWN, "SHARE_GRANT", grantId.toString());
    }

    private Checked check(ShareRequest request) {
        if (request.credentialIds() == null || request.credentialIds().isEmpty()) {
            throw invalid("Select at least one credential");
        }
        Set<UUID> ids = new LinkedHashSet<>(request.credentialIds());
        List<String> competencies = new ArrayList<>();
        for (UUID id : ids) {
            Credential credential = credentials.findById(id)
                    .orElseThrow(() -> access.deny("CREDENTIAL", String.valueOf(id)));
            access.requireOwner(credential.getLearnerId(), "CREDENTIAL", id);
            if (credential.isRevoked()) {
                throw invalid("A revoked credential cannot be shared");
            }
            competencies.add(jdbc.queryForObject("SELECT k.title FROM competency k JOIN credential c "
                    + "ON c.competency_id = k.id WHERE c.id = ?", String.class, id.toString()));
        }
        VerifierView verifier = verifierById(request.verifierId())
                .orElseThrow(() -> invalid("Select an active verifier"));
        String purpose = request.purpose() == null ? "" : request.purpose().strip();
        if (purpose.length() < 10 || purpose.length() > 500) {
            throw invalid("State a purpose of 10 to 500 characters");
        }
        LocalDate end = request.endDate() == null ? today().plusDays(30) : request.endDate();
        if (end.isBefore(today()) || end.isAfter(today().plusDays(365))) {
            throw invalid("The end date must be between today and 365 days from today");
        }
        return new Checked(ids, competencies, verifier, purpose, end);
    }

    private Optional<VerifierView> verifierById(UUID id) {
        return jdbc.query("SELECT u.id, u.full_name, v.organisation_name, u.email FROM verifier v "
                        + "JOIN app_user u ON u.id = v.user_id WHERE u.account_status = 'ACTIVE' AND u.id = ?",
                (rs, n) -> new VerifierView(UUID.fromString(rs.getString("id")), rs.getString("full_name"),
                        rs.getString("organisation_name"), rs.getString("email")),
                String.valueOf(id)).stream().findFirst();
    }

    private String newCode() {
        StringBuilder code = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            code.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        }
        return code.toString();
    }

    private static LocalDate today() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    private static ApiException invalid(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
