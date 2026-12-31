package com.skillproof.history;

import com.skillproof.audit.EventType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HistoryApi {
    private final HistoryService service;

    public HistoryApi(HistoryService service) {
        this.service = service;
    }

    @GetMapping("/api/history")
    public List<HistoryService.Entry> history(@RequestParam(required = false) EventType action,
            @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to) {
        return service.history(action, from, to);
    }
}
