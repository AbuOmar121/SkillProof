package com.skillproof.verification;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/verification")
public class VerificationApi {
    public record Check(@NotNull UUID grantId, @NotBlank @Size(max = 100) String identifier) {
    }

    private final VerificationService service;

    public VerificationApi(VerificationService service) {
        this.service = service;
    }

    @GetMapping("/shares/{code}")
    public VerificationService.SharedCredentials open(@PathVariable String code) {
        return service.openShare(code);
    }

    @PostMapping("/checks")
    public VerificationService.Response verify(@Valid @RequestBody Check body) {
        return service.verifyCredential(body.grantId(), body.identifier());
    }
}
