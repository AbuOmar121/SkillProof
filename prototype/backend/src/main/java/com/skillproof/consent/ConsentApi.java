package com.skillproof.consent;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConsentApi {
    private final ConsentService service;

    public ConsentApi(ConsentService service) {
        this.service = service;
    }

    @GetMapping("/verifiers")
    public List<ConsentService.VerifierView> verifiers(@RequestParam(defaultValue = "") String search) {
        return service.findVerifiers(search);
    }

    @PostMapping("/shares/review")
    public ConsentService.ShareReview review(@RequestBody ConsentService.ShareRequest body) {
        return service.reviewShare(body);
    }

    @PostMapping("/shares")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsentService.NewShare grant(@RequestBody ConsentService.ShareRequest body) {
        return service.grantConsent(body);
    }

    @GetMapping("/shares")
    public List<ShareViews.Grant> shares() {
        return service.listShares();
    }

    @PostMapping("/shares/{id}/withdraw")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@PathVariable UUID id) {
        service.withdrawConsent(id);
    }
}
