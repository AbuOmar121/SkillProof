package com.skillproof;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DatabaseSetupTest extends IntegrationTest {

    @Test
    void applicationConnectsWithTheRestrictedAccount() {
        assertThat(jdbc.queryForObject("SELECT CURRENT_USER()", String.class)).startsWith("skillproof_app@");
    }

    @Test
    void healthReportsDatabaseUp() {
        assertThat(http.getForObject("/api/health", String.class)).contains("\"database\":\"UP\"");
    }

    @Test
    void seedCreatesSyntheticUsersOnly() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM app_user WHERE email REGEXP "
                + "'^(admin|staff|learner|verifier)0[12]@example[.]test$'", Integer.class)).isEqualTo(7);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM app_user WHERE email NOT LIKE '%@example.test'", Integer.class)).isZero();
    }

    @Test
    void auditLogCannotBeChangedOrDeleted() {
        assertThatThrownBy(() -> jdbc.update("UPDATE audit_event SET actor_role = 'x'"))
                .hasStackTraceContaining("UPDATE command denied");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM audit_event"))
                .hasStackTraceContaining("DELETE command denied");
    }

    @Test
    void credentialsAndGrantsCannotBeDeleted() {
        assertThatThrownBy(() -> jdbc.update("DELETE FROM credential"))
                .hasStackTraceContaining("DELETE command denied");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM share_grant"))
                .hasStackTraceContaining("DELETE command denied");
    }
}
