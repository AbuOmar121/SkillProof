package com.skillproof.competency;

import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.EventType;
import com.skillproof.security.AccessPolicy;
import com.skillproof.web.ApiException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('ISSUER_STAFF')")
public class CompetencyService {
    public record Level(UUID id, String name, int rank) {
    }

    public record View(UUID id, String title, String description, String category, String evidenceCriteria,
            int version, boolean issuable, List<Level> levels) {
    }

    private final CompetencyRepository competencies;
    private final AttainmentLevelRepository levels;
    private final AccessPolicy access;
    private final AuditRecorder audit;

    public CompetencyService(CompetencyRepository competencies, AttainmentLevelRepository levels,
            AccessPolicy access, AuditRecorder audit) {
        this.competencies = competencies;
        this.levels = levels;
        this.access = access;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<View> list() {
        var membership = access.requireApprovedOrganisation();
        return competencies.findByOrganisationIdAndCurrentTrueOrderByTitle(membership.organisationId())
                .stream().map(this::view).toList();
    }

    @Transactional
    public UUID create(String title, String description, String category, String evidenceCriteria,
            List<String> levelNames) {
        var membership = access.requireApprovedOrganisation();
        String name = title.strip();
        if (competencies.existsByOrganisationIdAndTitleAndCurrentTrue(membership.organisationId(), name)) {
            throw new ApiException(HttpStatus.CONFLICT, "A competency with this title already exists");
        }
        Competency competency = competencies.saveAndFlush(new Competency(membership.organisationId(), name,
                description.strip(), category == null ? null : category.strip(), evidenceCriteria.strip()));
        for (int i = 0; i < levelNames.size(); i++) {
            levels.save(new AttainmentLevel(competency.getId(), levelNames.get(i).strip(), i + 1));
        }
        levels.flush();
        audit.record(EventType.COMPETENCY_CREATED, "COMPETENCY", competency.getId().toString());
        return competency.getId();
    }

    private View view(Competency c) {
        List<Level> ordered = levels.findByCompetencyIdOrderByLevelRank(c.getId()).stream()
                .map(l -> new Level(l.getId(), l.getName(), l.getLevelRank())).toList();
        return new View(c.getId(), c.getTitle(), c.description(), c.category(), c.evidenceCriteria(),
                c.getVersion(), c.isIssuable(), ordered);
    }
}
