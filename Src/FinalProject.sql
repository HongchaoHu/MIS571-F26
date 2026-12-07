.echo ON 
.mode list 
.separator "  |  "
.output DMS_ExlcreateTable_out.txt 
.open VehicleRepairs.DB

PRAGMA foreign_keys = ON; 

DROP TABLE IF EXISTS vendor; 
DROP TABLE IF EXISTS business_owner; 
DROP TABLE IF EXISTS audit; 
DROP TABLE IF EXISTS qa_audit; 
DROP TABLE IF EXISTS it_owner; 
DROP TABLE IF EXISTS it_audit; 
DROP TABLE IF EXISTS cyber_security_assessment; 


CREATE TABLE vendor (
             vendor_id INT CONSTRAINT vendor_pk PRIMARY KEY,
             vendor_name VARCHAR(100),
             vendor_contact VARCHAR(150));

CREATE TABLE business_owner (
             business_owner_id INT CONSTRAINT business_owner_pk PRIMARY KEY, 
             business_owner_name VARCHAR(100));

CREATE TABLE audit (
             audit_id INT CONSTRAINT audit_pk PRIMARY KEY, 
             vendor_id INT CONSTRAINT audit_vendor REFERENCES vendor(vendor_id), 
             business_owner_id CONSTRAINT audit_business_owner REFERENCES business_owner(business_owner_id), 
             audit_start_date DATE, 
             audit_completion_date DATE, 
             audit_status VARCHAR(20), 
             audit_category VARCHAR(50),
             comments_findings TEXT );

CREATE TABLE qa_audit (
             qa_audit_id INT CONSTRAINT qa_audit_pk PRIMARY KEY,
             audit_id INT CONSTRAINT qa_audit_id REFERENCES audit(audit_id), 
             qa_auditor_id INT, 
             qa_audit_status VARCHAR(20), 
             qa_audit_missing_docs TEXT );

CREATE TABLE it_owner (
             it_owner_id INT CONSTRAINT it_owner_pk PRIMARY KEY, 
             it_owner_name VARCHAR(100));

CREATE TABLE it_audit (
             it_audit_id INT CONSTRAINT it_audit_pk PRIMARY KEY,  
             audit_id INT CONSTRAINT it_audit_id REFERENCES audit(audit_id), 
             it_owner_id INT CONSTRAINT it_audit_owner REFERENCES it_owner(it_owner_id),
             it_audit_type VARCHAR(20), 
             it_physical_audit_schedule_date DATE, 
             it_paper_audit_questionnaire_status VARCHAR(30),
             it_audit_summary_status VARCHAR(30), 
             it_audit_missing_docs TEXT );

CREATE TABLE cyber_security_assessment (
             cyber_security_assessment_id INT CONSTRAINT cyber_security_assessment_pk PRIMARY KEY,   
             it_audit_id INT CONSTRAINT cyber_security_it_audit REFERENCES it_audit(it_audit_id),  
             cyber_security_assessment_type VARCHAR(50), 
             rsi_score DECIMAL(5,2), 
             dbi_score DECIMAL(5,2), 
             cyber_security_remediation_status VARCHAR(30) );


.output stdout
.echo off
