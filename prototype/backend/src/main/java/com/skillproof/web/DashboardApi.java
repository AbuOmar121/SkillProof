package com.skillproof.web;

import com.skillproof.security.CurrentUser;
import com.skillproof.user.UserRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardApi {
    private final UserRepository users;

    public DashboardApi(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/api/dashboard")
    public Map<String, String> dashboard() {
        return users.findById(CurrentUser.id())
                .map(u -> Map.of("role", u.getRole().name(), "fullName", u.getFullName()))
                .orElseThrow();
    }
}
