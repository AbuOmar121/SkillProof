package com.skillproof.seed;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Loads obviously synthetic demonstration data into an empty database. */
@Component
@ConditionalOnProperty(name = "skillproof.seed.enabled", havingValue = "true")
public class SeedData implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwords;
    private final String password;

    public SeedData(JdbcTemplate jdbc, PasswordEncoder passwords, @Value("${skillproof.seed.password}") String password) {
        if (password.length() < 8) {
            throw new IllegalStateException("SEED_PASSWORD must have at least 8 characters");
        }
        this.jdbc = jdbc;
        this.passwords = passwords;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM app_user", Integer.class) > 0) {
            return;
        }
        String hash = passwords.encode(password);

        user("Admin Test 01", "admin01@example.test", "ADMIN", hash);
        String computing = organisation("Computing Department (synthetic)", "DEPARTMENT", "computing@example.test");
        String partner = organisation("Training Partner (synthetic)", "PARTNER", "partner@example.test");

        staff(user("Staff Test 01", "staff01@example.test", "ISSUER_STAFF", hash), computing);
        staff(user("Staff Test 02", "staff02@example.test", "ISSUER_STAFF", hash), partner);
        for (int i = 1; i <= 2; i++) {
            String id = user("Learner Test 0" + i, "learner0" + i + "@example.test", "LEARNER", hash);
            jdbc.update("INSERT INTO learner (user_id, student_number, programme) VALUES (?, ?, ?)",
                    id, "SYN-000" + i, "Computing (synthetic)");
            String verifier = user("Verifier Test 0" + i, "verifier0" + i + "@example.test", "VERIFIER", hash);
            jdbc.update("INSERT INTO verifier (user_id, organisation_name, sector) VALUES (?, ?, ?)",
                    verifier, "Example Employer 0" + i, "Software");
        }
        competency(computing, "Database Design", "Designs a normalised relational schema.");
        competency(partner, "Teamwork", "Works effectively in a small project team.");
    }

    private String user(String name, String email, String role, String hash) {
        String id = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO app_user (id, full_name, email, password_hash, role, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)", id, name, email, hash, role, Timestamp.from(Instant.now()));
        return id;
    }

    private String organisation(String name, String type, String email) {
        String id = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO issuer_organisation (id, name, type, contact_email, organisation_status) "
                + "VALUES (?, ?, ?, ?, 'APPROVED')", id, name, type, email);
        return id;
    }

    private void staff(String userId, String organisationId) {
        jdbc.update("INSERT INTO issuer_staff (user_id, organisation_id, job_title) VALUES (?, ?, 'Assessor')",
                userId, organisationId);
    }

    private void competency(String organisationId, String title, String description) {
        String id = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO competency (id, competency_key, organisation_id, title, description, "
                + "category, evidence_criteria) VALUES (?, ?, ?, ?, ?, 'General', 'One assessed piece of work')",
                id, UUID.randomUUID().toString(), organisationId, title, description);
        List<String> levels = List.of("Foundation", "Intermediate", "Advanced");
        for (int rank = 1; rank <= levels.size(); rank++) {
            jdbc.update("INSERT INTO attainment_level (id, competency_id, name, level_rank) VALUES (?, ?, ?, ?)",
                    UUID.randomUUID().toString(), id, levels.get(rank - 1), rank);
        }
    }
}
