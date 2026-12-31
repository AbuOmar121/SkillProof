package com.skillproof.audit;

import com.skillproof.security.CurrentUser;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class HashChainAuditRecorder implements AuditRecorder {
    private final JdbcTemplate jdbc;
    private final TransactionTemplate joining;
    private final TransactionTemplate separate;

    public HashChainAuditRecorder(JdbcTemplate jdbc, PlatformTransactionManager transactions) {
        this.jdbc = jdbc;
        this.joining = new TransactionTemplate(transactions);
        this.separate = new TransactionTemplate(transactions);
        this.separate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void record(EventType type, String targetType, String targetId) {
        record(CurrentUser.actor(), type, targetType, targetId);
    }

    @Override
    public void record(Actor actor, EventType type, String targetType, String targetId) {
        joining.executeWithoutResult(status -> append(actor, type, targetType, targetId));
    }

    @Override
    public void recordDenial(String targetType, String targetId) {
        Actor actor = CurrentUser.actor();
        separate.executeWithoutResult(
                status -> append(actor, EventType.ACCESS_DENIED, targetType, targetId));
    }

    private void append(Actor actor, EventType type, String targetType, String targetId) {
        // The row lock makes concurrent events join the chain one at a time.
        String previous = jdbc.queryForObject(
                "SELECT last_hash FROM audit_chain_head WHERE id = 1 FOR UPDATE", String.class);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        String target = targetId.length() > 100 ? targetId.substring(0, 100) : targetId;
        String details = "{}";
        String hash = AuditHash.compute(now, actor.id(), actor.role(), type.name(), targetType, target,
                details, previous);
        jdbc.update("INSERT INTO audit_event (occurred_at, actor_id, actor_role, event_type, target_type, "
                        + "target_id, details, previous_hash, hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                LocalDateTime.ofInstant(now, ZoneOffset.UTC),
                actor.id() == null ? null : actor.id().toString(),
                actor.role(), type.name(), targetType, target, details, previous, hash);
        jdbc.update("UPDATE audit_chain_head SET last_hash = ? WHERE id = 1", hash);
    }
}
