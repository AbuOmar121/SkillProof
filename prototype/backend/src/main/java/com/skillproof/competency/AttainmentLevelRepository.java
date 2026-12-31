package com.skillproof.competency;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttainmentLevelRepository extends JpaRepository<AttainmentLevel, UUID> {
    List<AttainmentLevel> findByCompetencyIdOrderByLevelRank(UUID competencyId);
}
