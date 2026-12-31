package com.skillproof.competency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "competency")
public class Competency {
    @Id
    private UUID id;
    private UUID competencyKey;
    private int version;
    @Column(name = "is_current")
    private boolean current;
    private UUID organisationId;
    private String title;
    private String description;
    private String category;
    private String evidenceCriteria;
    private String competencyStatus;

    protected Competency() {
    }

    Competency(UUID organisationId, String title, String description, String category, String evidenceCriteria) {
        this.id = UUID.randomUUID();
        this.competencyKey = UUID.randomUUID();
        this.version = 1;
        this.current = true;
        this.organisationId = organisationId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.evidenceCriteria = evidenceCriteria;
        this.competencyStatus = "ACTIVE";
    }

    public UUID getId() {
        return id;
    }

    public int getVersion() {
        return version;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public String getTitle() {
        return title;
    }

    String description() {
        return description;
    }

    String category() {
        return category;
    }

    String evidenceCriteria() {
        return evidenceCriteria;
    }

    /** Only the current, not archived, version may be used for new credentials. */
    public boolean isIssuable() {
        return current && "ACTIVE".equals(competencyStatus);
    }
}
