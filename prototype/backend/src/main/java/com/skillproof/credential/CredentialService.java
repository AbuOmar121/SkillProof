package com.skillproof.credential;

import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.EventType;
import com.skillproof.competency.AttainmentLevel;
import com.skillproof.competency.AttainmentLevelRepository;
import com.skillproof.competency.Competency;
import com.skillproof.competency.CompetencyRepository;
import com.skillproof.competency.CompetencyService;
import com.skillproof.issuer.IssuerDirectory.Membership;
import com.skillproof.security.AccessPolicy;
import com.skillproof.security.CurrentUser;
import com.skillproof.web.ApiException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CredentialService {
    public record LearnerOption(UUID id, String name, String studentNumber) {
    }

    public record IssuanceOptions(List<LearnerOption> learners, List<CompetencyService.View> competencies) {
    }

    public record IssuanceSummary(String learner, String competency, int competencyVersion, String level,
            String issuer, IssuanceRequest request) {
    }

    public record Detail(CredentialViews.Summary credential, String competencyDescription,
            List<CredentialViews.EvidenceSummary> evidence, List<String> history, Map<String, Object> json) {
    }

    public record ReasonOption(String value, String label) {
    }

    private record Checked(Membership membership, String learnerName, Competency competency,
            AttainmentLevel level) {
    }

    private final CredentialRepository credentials;
    private final EvidenceRepository evidence;
    private final CredentialViews views;
    private final CompetencyRepository competencies;
    private final AttainmentLevelRepository levels;
    private final CompetencyService competencyService;
    private final AccessPolicy access;
    private final AuditRecorder audit;
    private final JdbcTemplate jdbc;

    public CredentialService(CredentialRepository credentials, EvidenceRepository evidence,
            CredentialViews views, CompetencyRepository competencies, AttainmentLevelRepository levels,
            CompetencyService competencyService, AccessPolicy access, AuditRecorder audit, JdbcTemplate jdbc) {
        this.credentials = credentials;
        this.evidence = evidence;
        this.views = views;
        this.competencies = competencies;
        this.levels = levels;
        this.competencyService = competencyService;
        this.access = access;
        this.audit = audit;
        this.jdbc = jdbc;
    }

    @PreAuthorize("hasRole('ISSUER_STAFF')")
    public IssuanceOptions startIssuance() {
        access.requireApprovedOrganisation();
        List<LearnerOption> learners = jdbc.query("SELECT u.id, u.full_name, l.student_number FROM learner l "
                        + "JOIN app_user u ON u.id = l.user_id WHERE u.account_status = 'ACTIVE' ORDER BY u.full_name",
                (rs, n) -> new LearnerOption(UUID.fromString(rs.getString("id")), rs.getString("full_name"),
                        rs.getString("student_number")));
        return new IssuanceOptions(learners,
                competencyService.list().stream().filter(CompetencyService.View::issuable).toList());
    }

    /** Validates and describes the credential without creating anything. */
    @PreAuthorize("hasRole('ISSUER_STAFF')")
    @Transactional(readOnly = true)
    public IssuanceSummary setAward(IssuanceRequest request) {
        Checked c = check(request);
        return new IssuanceSummary(c.learnerName(), c.competency().getTitle(), c.competency().getVersion(),
                c.level().getName(), c.membership().organisationName(), request);
    }

    @PreAuthorize("hasRole('ISSUER_STAFF')")
    @Transactional
    public UUID confirmIssuance(IssuanceRequest request) {
        Checked c = check(request);
        Credential credential = credentials.saveAndFlush(new Credential(request.learnerId(),
                c.competency().getId(), c.level().getId(), c.membership().organisationId(), CurrentUser.id(),
                request.validFrom(), request.validUntil()));
        evidence.saveAllAndFlush(request.evidence().stream()
                .map(item -> new Evidence(credential.getId(), item)).toList());
        audit.record(EventType.CREDENTIAL_ISSUED, "CREDENTIAL", credential.getId().toString());
        return credential.getId();
    }

    @PreAuthorize("hasRole('ISSUER_STAFF')")
    public List<CredentialViews.Summary> issued() {
        return views.ofOrganisation(access.requireApprovedOrganisation().organisationId());
    }

    @PreAuthorize("hasRole('ISSUER_STAFF')")
    public List<ReasonOption> requestRevocation(UUID id) {
        ownCredential(credentials.findById(id), id);
        return Arrays.stream(RevocationReason.values()).map(r -> new ReasonOption(r.name(), r.label())).toList();
    }

    @PreAuthorize("hasRole('ISSUER_STAFF')")
    @Transactional
    public void confirmRevocation(UUID id, RevocationReason reason, String comment) {
        Credential credential = ownCredential(credentials.lockById(id), id);
        if (credential.isRevoked()) {
            throw new ApiException(HttpStatus.CONFLICT, "Credential already revoked");
        }
        String note = comment == null || comment.isBlank() ? null : comment.strip();
        if (reason == RevocationReason.OTHER && note == null) {
            throw invalid("Give a comment for the reason Other");
        }
        credential.revoke(reason, note, CurrentUser.id());
        audit.record(EventType.CREDENTIAL_REVOKED, "CREDENTIAL", id.toString());
    }

    /** An unknown id is refused like another organisation's, so ids cannot be probed. */
    private Credential ownCredential(Optional<Credential> found, UUID id) {
        Membership membership = access.requireApprovedOrganisation();
        Credential credential = found.orElseThrow(() -> access.deny("CREDENTIAL", id.toString()));
        access.requireSameOrganisation(membership, credential.getOrganisationId(), "CREDENTIAL", id);
        return credential;
    }

    @PreAuthorize("hasRole('LEARNER')")
    public List<CredentialViews.Summary> portfolio() {
        return views.ofLearner(CurrentUser.id());
    }

    @PreAuthorize("hasRole('LEARNER')")
    public Detail portfolioEntry(UUID id) {
        // An unknown id is refused like another learner's, so ids cannot be probed.
        Credential credential = credentials.findById(id)
                .orElseThrow(() -> access.deny("CREDENTIAL", id.toString()));
        access.requireOwner(credential.getLearnerId(), "CREDENTIAL", id);
        CredentialViews.Summary summary = views.byId(id).orElseThrow();
        return new Detail(summary, views.competencyDescription(id), views.evidence(id),
                Stream.of(summary.issuedOn() + " — issued",
                        "EXPIRED".equals(summary.state()) ? summary.validUntil() + " — expired" : null,
                        credential.revocationSummary())
                        .filter(Objects::nonNull).toList(), views.json(summary));
    }

    private Checked check(IssuanceRequest request) {
        Membership membership = access.requireApprovedOrganisation();
        Competency competency = competencies.findById(request.competencyId())
                .orElseThrow(() -> invalid("Unknown competency"));
        access.requireSameOrganisation(membership, competency.getOrganisationId(), "COMPETENCY",
                competency.getId());
        if (!competency.isIssuable()) {
            throw invalid("This competency is archived or out of date");
        }
        AttainmentLevel level = levels.findById(request.levelId())
                .filter(l -> l.getCompetencyId().equals(competency.getId()))
                .orElseThrow(() -> invalid("The level does not belong to this competency"));
        String learner = jdbc.query("SELECT u.full_name FROM learner l JOIN app_user u ON u.id = l.user_id "
                        + "WHERE u.id = ? AND u.account_status = 'ACTIVE'",
                (rs, n) -> rs.getString(1), request.learnerId().toString())
                .stream().findFirst().orElseThrow(() -> invalid("Select an active learner"));
        if (request.validFrom().isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw invalid("Valid from cannot be in the future");
        }
        if (request.validUntil() != null && !request.validUntil().isAfter(request.validFrom())) {
            throw invalid("Valid until must be later than valid from");
        }
        for (IssuanceRequest.EvidenceItem item : request.evidence()) {
            boolean name = item.fileName() != null && !item.fileName().isBlank();
            boolean hash = item.fileHash() != null && !item.fileHash().isBlank();
            if (name != hash) {
                throw invalid("Give both the file name and its SHA-256 value, or neither");
            }
        }
        return new Checked(membership, learner, competency, level);
    }

    private static ApiException invalid(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
