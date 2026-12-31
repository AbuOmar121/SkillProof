package com.skillproof.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.TreeMap;
import java.util.UUID;

/** Canonical form and SHA-256 of one audit event, used to write and to check the chain. */
public final class AuditHash {
    private static final ObjectMapper JSON =
            new ObjectMapper().enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);

    private AuditHash() {
    }

    public static String compute(Instant occurredAt, UUID actorId, String actorRole, String eventType,
            String targetType, String targetId, String details, String previousHash) {
        StringBuilder content = new StringBuilder();
        for (Object field : new Object[] {occurredAt, actorId, actorRole, eventType, targetType, targetId,
                canonicalJson(details), previousHash}) {
            String value = field == null ? "" : field.toString();
            // Length prefixes stop two different field lists from producing the same text.
            content.append(value.length()).append(':').append(value);
        }
        return sha256(content.toString());
    }

    /** MySQL reorders JSON keys and spacing, so the stored text is normalised before hashing. */
    private static String canonicalJson(String json) {
        try {
            return JSON.writeValueAsString(JSON.readValue(json, TreeMap.class));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Audit details are not a JSON object", e);
        }
    }

    public static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
