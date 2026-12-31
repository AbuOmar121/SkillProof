package com.skillproof.auth;

import com.skillproof.audit.Actor;
import com.skillproof.audit.AuditRecorder;
import com.skillproof.audit.EventType;
import com.skillproof.security.TokenService;
import com.skillproof.user.Role;
import com.skillproof.user.User;
import com.skillproof.user.UserRepository;
import com.skillproof.user.Verifier;
import com.skillproof.user.VerifierRepository;
import com.skillproof.web.ApiException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    public record Session(String token, String role, String fullName) {
    }

    private final UserRepository users;
    private final VerifierRepository verifiers;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    private final AuditRecorder audit;
    private final String unknownUserHash;

    public AuthService(UserRepository users, VerifierRepository verifiers, PasswordEncoder passwords,
            TokenService tokens, AuditRecorder audit) {
        this.users = users;
        this.verifiers = verifiers;
        this.passwords = passwords;
        this.tokens = tokens;
        this.audit = audit;
        this.unknownUserHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public Session signIn(String email, String password) {
        User user = users.findByEmail(normalise(email)).orElse(null);
        // Always run one hash comparison, so timing does not reveal whether the e-mail exists.
        boolean matches = fitsBcrypt(password)
                && passwords.matches(password, user == null ? unknownUserHash : user.getPasswordHash());
        if (user == null || !matches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (!user.isActive() || users.countSuspendedOrganisations(user.getId().toString()) > 0) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Account not active");
        }
        audit.record(new Actor(user.getId(), user.getRole().name()), EventType.USER_LOGIN,
                "USER", user.getId().toString());
        return new Session(tokens.issue(user), user.getRole().name(), user.getFullName());
    }

    @Transactional
    public UUID registerVerifier(String fullName, String organisationName, String email, String password) {
        if (!fitsBcrypt(password)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        String address = normalise(email);
        if (users.existsByEmail(address)) {
            throw new ApiException(HttpStatus.CONFLICT, "This e-mail is already registered");
        }
        User user = users.saveAndFlush(
                new User(fullName.strip(), address, passwords.encode(password), Role.VERIFIER));
        verifiers.saveAndFlush(new Verifier(user.getId(), organisationName.strip(), null));
        audit.record(new Actor(user.getId(), Role.VERIFIER.name()), EventType.USER_REGISTERED,
                "USER", user.getId().toString());
        return user.getId();
    }

    private static String normalise(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static boolean fitsBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
