package com.skillproof.competency;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "attainment_level")
public class AttainmentLevel {
    @Id
    private UUID id;
    private UUID competencyId;
    private String name;
    private int levelRank;

    protected AttainmentLevel() {
    }

    AttainmentLevel(UUID competencyId, String name, int levelRank) {
        this.id = UUID.randomUUID();
        this.competencyId = competencyId;
        this.name = name;
        this.levelRank = levelRank;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompetencyId() {
        return competencyId;
    }

    public String getName() {
        return name;
    }

    public int getLevelRank() {
        return levelRank;
    }
}
