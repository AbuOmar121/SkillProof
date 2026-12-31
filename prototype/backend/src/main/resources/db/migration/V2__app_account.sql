-- Restricted application account (FR-41)
CREATE USER IF NOT EXISTS 'skillproof_app'@'%' IDENTIFIED BY '${appDbPassword}';
GRANT SELECT, INSERT, UPDATE ON skillproof.app_user TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.issuer_organisation TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.learner TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.issuer_staff TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.verifier TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.competency TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON skillproof.attainment_level TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.credential TO 'skillproof_app'@'%';
GRANT SELECT, INSERT ON skillproof.evidence TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.share_grant TO 'skillproof_app'@'%';
GRANT SELECT, INSERT ON skillproof.share_grant_item TO 'skillproof_app'@'%';
GRANT SELECT, INSERT ON skillproof.verification_record TO 'skillproof_app'@'%';
GRANT SELECT, INSERT ON skillproof.audit_event TO 'skillproof_app'@'%';
GRANT SELECT, UPDATE ON skillproof.audit_chain_head TO 'skillproof_app'@'%';
GRANT SELECT, INSERT, UPDATE ON skillproof.notification TO 'skillproof_app'@'%';
