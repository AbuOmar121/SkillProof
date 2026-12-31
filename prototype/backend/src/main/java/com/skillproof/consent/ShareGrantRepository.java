package com.skillproof.consent;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShareGrantRepository extends JpaRepository<ShareGrant, UUID> {
    /** Locks the row, so a withdrawal and a check of the same grant cannot overlap. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM ShareGrant g WHERE g.id = :id")
    Optional<ShareGrant> lockById(@Param("id") UUID id);

    Optional<ShareGrant> findByShareCode(String shareCode);
}
