-- Generated from tasks-done/phase-5-system-design/T5.6 (Section 5.3.3)
CREATE TABLE app_user (
  id                 CHAR(36)     NOT NULL,
  full_name          VARCHAR(120) NOT NULL,
  email              VARCHAR(254) NOT NULL,
  password_hash      VARCHAR(100) NOT NULL,
  role               ENUM('ADMIN','ISSUER_STAFF','LEARNER','VERIFIER') NOT NULL,
  account_status     ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
  failed_login_count INT          NOT NULL DEFAULT 0,
  locked_until       DATETIME(6)  NULL,
  created_at         DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_user_email (email)
);

CREATE TABLE issuer_organisation (
  id                  CHAR(36)     NOT NULL,
  name                VARCHAR(160) NOT NULL,
  type                ENUM('DEPARTMENT','PARTNER') NOT NULL,
  contact_email       VARCHAR(254) NOT NULL,
  organisation_status ENUM('PENDING','APPROVED','SUSPENDED') NOT NULL DEFAULT 'PENDING',
  PRIMARY KEY (id),
  UNIQUE KEY uq_org_name (name)
);

CREATE TABLE learner (
  user_id        CHAR(36)     NOT NULL,
  student_number VARCHAR(20)  NOT NULL,
  programme      VARCHAR(120) NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uq_learner_number (student_number),
  CONSTRAINT fk_learner_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE TABLE issuer_staff (
  user_id         CHAR(36)     NOT NULL,
  organisation_id CHAR(36)     NOT NULL,
  job_title       VARCHAR(120) NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uq_staff_org (user_id, organisation_id),
  CONSTRAINT fk_staff_user FOREIGN KEY (user_id) REFERENCES app_user (id),
  CONSTRAINT fk_staff_org FOREIGN KEY (organisation_id) REFERENCES issuer_organisation (id)
);

CREATE TABLE verifier (
  user_id           CHAR(36)     NOT NULL,
  organisation_name VARCHAR(160) NOT NULL,
  sector            VARCHAR(80)  NULL,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_verifier_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE TABLE competency (
  id                CHAR(36)     NOT NULL,
  competency_key    CHAR(36)     NOT NULL,
  version           INT          NOT NULL DEFAULT 1,
  is_current        BOOLEAN      NOT NULL DEFAULT TRUE,
  organisation_id   CHAR(36)     NOT NULL,
  title             VARCHAR(160) NOT NULL,
  description       TEXT         NOT NULL,
  category          VARCHAR(80)  NULL,
  evidence_criteria TEXT         NOT NULL,
  competency_status ENUM('ACTIVE','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
  current_title     VARCHAR(160) GENERATED ALWAYS AS (IF(is_current, title, NULL)) STORED,
  PRIMARY KEY (id),
  UNIQUE KEY uq_competency_version (competency_key, version),
  UNIQUE KEY uq_competency_title (organisation_id, current_title),
  UNIQUE KEY uq_competency_org (id, organisation_id),
  CONSTRAINT fk_competency_org FOREIGN KEY (organisation_id) REFERENCES issuer_organisation (id),
  CONSTRAINT ck_competency_version CHECK (version >= 1)
);

CREATE TABLE attainment_level (
  id            CHAR(36)     NOT NULL,
  competency_id CHAR(36)     NOT NULL,
  name          VARCHAR(60)  NOT NULL,
  level_rank    INT          NOT NULL,
  descriptor    VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_level_rank (competency_id, level_rank),
  UNIQUE KEY uq_level_competency (id, competency_id),
  CONSTRAINT fk_level_competency FOREIGN KEY (competency_id) REFERENCES competency (id),
  CONSTRAINT ck_level_rank CHECK (level_rank >= 1)
);

CREATE TABLE credential (
  id                  CHAR(36)    NOT NULL,
  learner_id          CHAR(36)    NOT NULL,
  competency_id       CHAR(36)    NOT NULL,
  level_id            CHAR(36)    NOT NULL,
  organisation_id     CHAR(36)    NOT NULL,
  issued_by           CHAR(36)    NOT NULL,
  issued_at           DATETIME(6) NOT NULL,
  valid_from          DATE        NOT NULL,
  valid_until         DATE        NULL,
  lifecycle_state     ENUM('ACTIVE','EXPIRED','REVOKED') NOT NULL DEFAULT 'ACTIVE',
  integrity_hash      CHAR(64)    NOT NULL,
  revocation_reason   ENUM('ISSUED_IN_ERROR','EVIDENCE_INVALIDATED','MISCONDUCT','SUPERSEDED','OTHER') NULL,
  revocation_comment  VARCHAR(500) NULL,
  revoked_at          DATETIME(6) NULL,
  revoked_by          CHAR(36)    NULL,
  replaces_id         CHAR(36)    NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_credential_replaces (replaces_id),
  KEY ix_credential_learner (learner_id, lifecycle_state),
  KEY ix_credential_org (organisation_id, lifecycle_state),
  KEY ix_credential_expiry (lifecycle_state, valid_until),
  CONSTRAINT fk_credential_learner FOREIGN KEY (learner_id) REFERENCES learner (user_id),
  CONSTRAINT fk_credential_competency FOREIGN KEY (competency_id, organisation_id)
    REFERENCES competency (id, organisation_id),
  CONSTRAINT fk_credential_level FOREIGN KEY (level_id, competency_id)
    REFERENCES attainment_level (id, competency_id),
  CONSTRAINT fk_credential_issuer FOREIGN KEY (issued_by, organisation_id)
    REFERENCES issuer_staff (user_id, organisation_id),
  CONSTRAINT fk_credential_revoker FOREIGN KEY (revoked_by, organisation_id)
    REFERENCES issuer_staff (user_id, organisation_id),
  CONSTRAINT fk_credential_replaces FOREIGN KEY (replaces_id) REFERENCES credential (id),
  CONSTRAINT ck_credential_dates CHECK (valid_until IS NULL OR valid_until > valid_from),
  CONSTRAINT ck_credential_revocation CHECK (
    (lifecycle_state = 'REVOKED' AND revocation_reason IS NOT NULL
       AND revoked_at IS NOT NULL AND revoked_by IS NOT NULL)
    OR (lifecycle_state <> 'REVOKED' AND revocation_reason IS NULL
       AND revoked_at IS NULL AND revoked_by IS NULL)),
  CONSTRAINT ck_credential_comment CHECK (
    revocation_reason IS NULL OR revocation_reason <> 'OTHER' OR revocation_comment IS NOT NULL)
);

CREATE TABLE evidence (
  id            CHAR(36)     NOT NULL,
  credential_id CHAR(36)     NOT NULL,
  type          VARCHAR(40)  NOT NULL,
  title         VARCHAR(160) NOT NULL,
  description   TEXT         NOT NULL,
  evidence_date DATE         NOT NULL,
  assessor      VARCHAR(120) NOT NULL,
  reference_url VARCHAR(500) NULL,
  file_name     VARCHAR(255) NULL,
  file_hash     CHAR(64)     NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_evidence_credential FOREIGN KEY (credential_id) REFERENCES credential (id)
);

CREATE TABLE share_grant (
  id           CHAR(36)     NOT NULL,
  learner_id   CHAR(36)     NOT NULL,
  verifier_id  CHAR(36)     NOT NULL,
  purpose      VARCHAR(500) NOT NULL,
  share_code   CHAR(12)     NOT NULL,
  consented_at DATETIME(6)  NOT NULL,
  end_date     DATE         NOT NULL,
  grant_status ENUM('ACTIVE','WITHDRAWN','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
  withdrawn_at DATETIME(6)  NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_grant_code (share_code),
  KEY ix_grant_verifier (verifier_id, grant_status),
  KEY ix_grant_learner (learner_id, grant_status),
  KEY ix_grant_expiry (grant_status, end_date),
  CONSTRAINT fk_grant_learner FOREIGN KEY (learner_id) REFERENCES learner (user_id),
  CONSTRAINT fk_grant_verifier FOREIGN KEY (verifier_id) REFERENCES verifier (user_id),
  CONSTRAINT ck_grant_purpose CHECK (CHAR_LENGTH(purpose) >= 10),
  CONSTRAINT ck_grant_withdrawn CHECK ((grant_status = 'WITHDRAWN') = (withdrawn_at IS NOT NULL))
);

CREATE TABLE share_grant_item (
  grant_id      CHAR(36) NOT NULL,
  credential_id CHAR(36) NOT NULL,
  PRIMARY KEY (grant_id, credential_id),
  CONSTRAINT fk_item_grant FOREIGN KEY (grant_id) REFERENCES share_grant (id),
  CONSTRAINT fk_item_credential FOREIGN KEY (credential_id) REFERENCES credential (id)
);

CREATE TABLE verification_record (
  id                   CHAR(36)     NOT NULL,
  verifier_id          CHAR(36)     NOT NULL,
  grant_id             CHAR(36)     NOT NULL,
  credential_id        CHAR(36)     NULL,
  submitted_identifier VARCHAR(100) NOT NULL,
  result               ENUM('VALID','EXPIRED','REVOKED','UNVERIFIED') NOT NULL,
  checked_at           DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY ix_verification_verifier (verifier_id, checked_at),
  KEY ix_verification_grant (grant_id, checked_at),
  CONSTRAINT fk_verification_verifier FOREIGN KEY (verifier_id) REFERENCES verifier (user_id),
  CONSTRAINT fk_verification_grant FOREIGN KEY (grant_id) REFERENCES share_grant (id),
  CONSTRAINT fk_verification_credential FOREIGN KEY (credential_id) REFERENCES credential (id)
);

CREATE TABLE audit_event (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  occurred_at   DATETIME(6)  NOT NULL,
  actor_id      CHAR(36)     NULL,
  actor_role    VARCHAR(20)  NOT NULL,
  event_type    VARCHAR(40)  NOT NULL,
  target_type   VARCHAR(40)  NOT NULL,
  target_id     VARCHAR(100) NOT NULL,
  details       JSON         NOT NULL,
  previous_hash CHAR(64)     NOT NULL,
  hash          CHAR(64)     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_audit_previous (previous_hash),
  KEY ix_audit_target (target_type, target_id),
  KEY ix_audit_time (occurred_at),
  CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES app_user (id)
);

CREATE TABLE audit_chain_head (
  id        TINYINT  NOT NULL,
  last_hash CHAR(64) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT ck_chain_single CHECK (id = 1)
);
INSERT INTO audit_chain_head VALUES (1, REPEAT('0', 64));

CREATE TABLE notification (
  id           CHAR(36)     NOT NULL,
  recipient_id CHAR(36)     NOT NULL,
  type         VARCHAR(40)  NOT NULL,
  message      VARCHAR(300) NOT NULL,
  is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at   DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY ix_notification_recipient (recipient_id, is_read),
  CONSTRAINT fk_notification_user FOREIGN KEY (recipient_id) REFERENCES app_user (id)
);
