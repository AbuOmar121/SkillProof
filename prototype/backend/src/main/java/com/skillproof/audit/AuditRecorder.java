package com.skillproof.audit;

public interface AuditRecorder {
    /** Records an action of the signed-in user, inside the caller's transaction. */
    void record(EventType type, String targetType, String targetId);

    /** Same, for actions where the actor is not yet signed in (sign-in, registration). */
    void record(Actor actor, EventType type, String targetType, String targetId);

    /** Records a refused request in its own transaction, so it survives the rejection. */
    void recordDenial(String targetType, String targetId);
}
