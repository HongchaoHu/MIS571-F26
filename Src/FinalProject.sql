-- Schema and indexes for the bundled vendor_audit.db.
-- Run against an empty SQLite database; this script does not insert sample data.
-- The populated demo database is in VendorAuditApplicationGroup1/app/src/main/assets.
PRAGMA foreign_keys = ON;

CREATE TABLE vendor (
    vendor_id VARCHAR(10) CONSTRAINT vendor_pk PRIMARY KEY,
    vendor_name VARCHAR(100) NOT NULL,
    vendor_contact VARCHAR(150)
);

CREATE TABLE business_owner (
    business_owner_id INT CONSTRAINT business_owner_pk PRIMARY KEY,
    business_owner VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE qa_auditor (
    qa_auditor_id INT CONSTRAINT qa_auditor_pk PRIMARY KEY,
    qa_auditor VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE it_owner (
    it_owner_id INT CONSTRAINT it_owner_pk PRIMARY KEY,
    it_owner VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE audit (
    audit_id VARCHAR(10) CONSTRAINT audit_pk PRIMARY KEY,
    vendor_id VARCHAR(10) NOT NULL CONSTRAINT audit_vendor REFERENCES vendor(vendor_id),
    business_owner_id INT NOT NULL CONSTRAINT audit_business_owner REFERENCES business_owner(business_owner_id),
    audit_category VARCHAR(50),
    audit_start_date DATE,
    audit_status VARCHAR(20) CHECK (audit_status IN ('Completed','In Progress')),
    audit_completion_date DATE,
    comments_findings TEXT
);

CREATE TABLE qa_audit (
    qa_audit_id INT CONSTRAINT qa_audit_pk PRIMARY KEY,
    audit_id VARCHAR(10) NOT NULL UNIQUE CONSTRAINT qa_audit_audit REFERENCES audit(audit_id),
    qa_auditor_id INT NOT NULL CONSTRAINT qa_audit_auditor REFERENCES qa_auditor(qa_auditor_id),
    qa_audit_status VARCHAR(20),
    qa_audit_missing_docs TEXT
);

CREATE TABLE it_audit (
    it_audit_id INT CONSTRAINT it_audit_pk PRIMARY KEY,
    audit_id VARCHAR(10) NOT NULL UNIQUE CONSTRAINT it_audit_audit REFERENCES audit(audit_id),
    it_owner_id INT NOT NULL CONSTRAINT it_audit_owner REFERENCES it_owner(it_owner_id),
    it_audit_type VARCHAR(20) CHECK (it_audit_type IN ('Paper','Physical')),
    it_physical_audit_schedule_date DATE,
    it_paper_audit_questionnaire_status VARCHAR(30),
    it_audit_summary_status VARCHAR(30),
    it_audit_missing_docs TEXT
);

CREATE TABLE cyber_security_assessment (
    cyber_security_assessment_id INT CONSTRAINT cyber_security_assessment_pk PRIMARY KEY,
    it_audit_id INT NOT NULL UNIQUE CONSTRAINT cyber_security_it_audit REFERENCES it_audit(it_audit_id),
    cyber_security_assessment_type VARCHAR(50),
    RSI DECIMAL(5,3),
    DBI DECIMAL(5,3),
    cyber_security_remediation VARCHAR(30)
);

CREATE INDEX idx_vendor_name ON vendor(vendor_name);
CREATE INDEX idx_audit_status ON audit(audit_status);
CREATE INDEX idx_audit_category ON audit(audit_category);
CREATE INDEX idx_audit_business_owner ON audit(business_owner_id);
CREATE INDEX idx_qa_auditor ON qa_audit(qa_auditor_id);
CREATE INDEX idx_it_owner ON it_audit(it_owner_id);
CREATE INDEX idx_it_summary ON it_audit(it_audit_summary_status);
CREATE INDEX idx_cyber_remediation ON cyber_security_assessment(cyber_security_remediation);
