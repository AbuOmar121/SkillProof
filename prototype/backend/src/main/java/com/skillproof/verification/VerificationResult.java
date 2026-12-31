package com.skillproof.verification;

/** The only four answers a verifier can get. */
public enum VerificationResult {
    VALID, EXPIRED, REVOKED, UNVERIFIED;

    /** The rules of FR-31, in order (Table 4-7). */
    static VerificationResult of(boolean intact, boolean issuerApproved, boolean revoked, boolean pastValidity) {
        if (!intact || !issuerApproved) {
            return UNVERIFIED;
        }
        if (revoked) {
            return REVOKED;
        }
        return pastValidity ? EXPIRED : VALID;
    }
}
