package com.skillproof.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /** Number of not-approved organisations the user belongs to as staff (0 or 1). */
    @Query(nativeQuery = true, value = "SELECT COUNT(*) FROM issuer_staff s "
            + "JOIN issuer_organisation o ON o.id = s.organisation_id "
            + "WHERE s.user_id = :userId AND o.organisation_status = 'SUSPENDED'")
    long countSuspendedOrganisations(@Param("userId") String userId);
}
