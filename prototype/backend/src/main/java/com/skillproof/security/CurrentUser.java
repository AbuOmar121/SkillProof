package com.skillproof.security;

import com.skillproof.audit.Actor;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** The signed-in user of the current request. */
public final class CurrentUser {
    private CurrentUser() {
    }

    public static Actor actor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            String role = token.getAuthorities().iterator().next().getAuthority().substring("ROLE_".length());
            return new Actor(UUID.fromString(token.getName()), role);
        }
        return Actor.ANONYMOUS;
    }

    public static UUID id() {
        UUID id = actor().id();
        if (id == null) {
            throw new IllegalStateException("No signed-in user");
        }
        return id;
    }
}
