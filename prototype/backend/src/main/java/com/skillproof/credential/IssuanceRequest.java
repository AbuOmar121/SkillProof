package com.skillproof.credential;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record IssuanceRequest(
        @NotNull UUID learnerId,
        @NotNull UUID competencyId,
        @NotNull UUID levelId,
        @NotNull LocalDate validFrom,
        LocalDate validUntil,
        @NotEmpty(message = "At least one evidence item is required") @Size(max = 20)
        List<@Valid @NotNull EvidenceItem> evidence) {

    public record EvidenceItem(
            @NotBlank @Size(max = 40) String type,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 2000) String description,
            @NotNull @PastOrPresent LocalDate date,
            @NotBlank @Size(max = 120) String assessor,
            // Only web addresses, so a stored link can never run script.
            @Size(max = 500) @Pattern(regexp = "^$|^https?://.+", message = "must start with http:// or https://")
            String referenceUrl,
            @Size(max = 255) String fileName,
            @Pattern(regexp = "^$|^[0-9a-fA-F]{64}$", message = "must be a SHA-256 value") String fileHash) {
    }
}
