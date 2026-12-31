package com.skillproof.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "verifier")
public class Verifier {
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID userId;
    private String organisationName;
    private String sector;

    protected Verifier() {
    }

    public Verifier(UUID userId, String organisationName, String sector) {
        this.userId = userId;
        this.organisationName = organisationName;
        this.sector = sector;
    }
}
