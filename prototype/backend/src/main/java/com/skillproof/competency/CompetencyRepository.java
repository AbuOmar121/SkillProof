package com.skillproof.competency;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetencyRepository extends JpaRepository<Competency, UUID> {
    List<Competency> findByOrganisationIdAndCurrentTrueOrderByTitle(UUID organisationId);

    boolean existsByOrganisationIdAndTitleAndCurrentTrue(UUID organisationId, String title);
}
