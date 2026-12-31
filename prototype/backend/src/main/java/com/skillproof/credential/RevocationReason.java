package com.skillproof.credential;

public enum RevocationReason {
    ISSUED_IN_ERROR("Issued in error"),
    EVIDENCE_INVALIDATED("Evidence invalidated"),
    MISCONDUCT("Misconduct"),
    SUPERSEDED("Superseded"),
    OTHER("Other");

    private final String label;

    RevocationReason(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
