package com.skillproof.audit;

import java.util.UUID;

/** Who performed an audited action. The id is null for the system and anonymous callers. */
public record Actor(UUID id, String role) {
    public static final Actor ANONYMOUS = new Actor(null, "ANONYMOUS");
    public static final Actor SYSTEM = new Actor(null, "SYSTEM");
}
