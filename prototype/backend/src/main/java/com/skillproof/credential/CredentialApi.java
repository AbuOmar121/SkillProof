package com.skillproof.credential;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CredentialApi {
    private final CredentialService service;

    public CredentialApi(CredentialService service) {
        this.service = service;
    }

    @GetMapping("/issuance/options")
    public CredentialService.IssuanceOptions options() {
        return service.startIssuance();
    }

    @PostMapping("/credentials/preview")
    public CredentialService.IssuanceSummary preview(@Valid @RequestBody IssuanceRequest body) {
        return service.setAward(body);
    }

    @PostMapping("/credentials")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> issue(@Valid @RequestBody IssuanceRequest body) {
        return Map.of("id", service.confirmIssuance(body));
    }

    @GetMapping("/credentials")
    public List<CredentialViews.Summary> issued() {
        return service.issued();
    }

    public record Revocation(@NotNull RevocationReason reason, @Size(max = 500) String comment) {
    }

    @GetMapping("/credentials/{id}/revocation")
    public List<CredentialService.ReasonOption> revocationOptions(@PathVariable UUID id) {
        return service.requestRevocation(id);
    }

    @PostMapping("/credentials/{id}/revocation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable UUID id, @Valid @RequestBody Revocation body) {
        service.confirmRevocation(id, body.reason(), body.comment());
    }

    @GetMapping("/portfolio")
    public List<CredentialViews.Summary> portfolio() {
        return service.portfolio();
    }

    @GetMapping("/portfolio/{id}")
    public CredentialService.Detail portfolioEntry(@PathVariable UUID id) {
        return service.portfolioEntry(id);
    }
}
