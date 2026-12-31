package com.skillproof.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApi {
    public record SignIn(@NotBlank String email, @NotBlank String password) {
    }

    public record Registration(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(max = 160) String organisationName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank
            @Pattern(regexp = "(?=.*\\p{L})(?=.*\\d).{8,}",
                    message = "must have at least 8 characters with letters and digits")
            String password) {
    }

    private final AuthService auth;

    public AuthApi(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/sign-in")
    public AuthService.Session signIn(@Valid @RequestBody SignIn body) {
        return auth.signIn(body.email(), body.password());
    }

    @PostMapping("/register-verifier")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> register(@Valid @RequestBody Registration body) {
        return Map.of("id", auth.registerVerifier(
                body.fullName(), body.organisationName(), body.email(), body.password()));
    }
}
