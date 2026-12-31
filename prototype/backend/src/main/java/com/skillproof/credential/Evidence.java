package com.skillproof.credential;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "evidence")
public class Evidence {
    @Id
    private UUID id;
    private UUID credentialId;
    private String type;
    private String title;
    private String description;
    private LocalDate evidenceDate;
    private String assessor;
    private String referenceUrl;
    private String fileName;
    private String fileHash;

    protected Evidence() {
    }

    Evidence(UUID credentialId, IssuanceRequest.EvidenceItem item) {
        this.id = UUID.randomUUID();
        this.credentialId = credentialId;
        this.type = item.type().strip();
        this.title = item.title().strip();
        this.description = item.description().strip();
        this.evidenceDate = item.date();
        this.assessor = item.assessor().strip();
        this.referenceUrl = blankToNull(item.referenceUrl());
        this.fileName = blankToNull(item.fileName());
        this.fileHash = blankToNull(item.fileHash());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
