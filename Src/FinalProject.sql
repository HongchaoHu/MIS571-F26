PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS cyber_security_assessment;
DROP TABLE IF EXISTS it_audit;
DROP TABLE IF EXISTS qa_audit;
DROP TABLE IF EXISTS audit;
DROP TABLE IF EXISTS it_owner;
DROP TABLE IF EXISTS qa_auditor;
DROP TABLE IF EXISTS business_owner;
DROP TABLE IF EXISTS vendor;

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
    audit_status VARCHAR(20) CHECK (audit_status IN ('Completed', 'In Progress')),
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
    it_audit_type VARCHAR(20) CHECK (it_audit_type IN ('Paper', 'Physical')),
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
