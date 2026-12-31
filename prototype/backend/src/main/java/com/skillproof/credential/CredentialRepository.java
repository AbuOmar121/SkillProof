package com.skillproof.credential;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CredentialRepository extends JpaRepository<Credential, UUID> {
    /** Locks the row, so the same credential cannot be revoked twice at once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Credential c WHERE c.id = :id")
    Optional<Credential> lockById(@Param("id") UUID id);
}
