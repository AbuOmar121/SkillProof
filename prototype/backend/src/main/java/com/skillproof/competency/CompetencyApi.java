package com.skillproof.competency;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/competencies")
public class CompetencyApi {
    public record NewCompetency(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 2000) String description,
            @Size(max = 80) String category,
            @NotBlank @Size(max = 2000) String evidenceCriteria,
            @NotEmpty @Size(max = 10) List<@NotBlank @Size(max = 60) String> levels) {
    }

    private final CompetencyService service;

    public CompetencyApi(CompetencyService service) {
        this.service = service;
    }

    @GetMapping
    public List<CompetencyService.View> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> create(@Valid @RequestBody NewCompetency body) {
        return Map.of("id", service.create(body.title(), body.description(), body.category(),
                body.evidenceCriteria(), body.levels()));
    }
}
