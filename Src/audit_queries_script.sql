-- Query 1: Search Vendors: Find vendors by name or ID and display their contact information and audit status.
SELECT 
	vendor.vendor_id,
	vendor.vendor_name,
	vendor.vendor_contact,
	audit.audit_status
FROM 
	vendor
		JOIN audit ON vendor.vendor_id = audit.vendor_id
WHERE vendor.vendor_name = 'MedTech Solutions' OR vendor.vendor_id = 'V001'

-- Query 2: View Audit Details: Display a selected audit's vendor, dates, assigned employees, review statuses, cybersecurity scores, and findings.
-- Note: where statement would have to have a question mark replace the placeholder record for android studio
SELECT
	audit.vendor_id,
	vendor.vendor_name,
	audit.audit_start_date,
	audit.audit_completion_date,
	business_owner.business_owner,
	qa_auditor.qa_auditor,
	it_owner.it_owner,
	audit.audit_status,
	qa_audit.qa_audit_status,
	it_audit.it_audit_summary_status,
	cyber_security_assessment.DBI,
	cyber_security_assessment.RSI,
	audit.comments_findings
FROM audit
	JOIN vendor ON audit.vendor_id = vendor.vendor_id
	JOIN business_owner ON audit.business_owner_id = business_owner.business_owner_id
	JOIN qa_audit ON audit.audit_id = qa_audit.audit_id
	JOIN qa_auditor ON qa_audit.qa_auditor_id = qa_auditor.qa_auditor_id
	JOIN it_audit ON audit.audit_id = it_audit.audit_id
	JOIN it_owner ON it_audit.it_owner_id = it_owner.it_owner_id
	JOIN cyber_security_assessment ON it_audit.it_audit_id = cyber_security_assessment.it_audit_id
WHERE audit.audit_id = 'A001'

-- Query 3: List In-Progress Audits: Show ongoing audits with their vendors, start dates, and Business Owners.
SELECT
	audit.audit_id,
	vendor.vendor_name,
	audit.audit_start_date,
	business_owner.business_owner
FROM audit
	JOIN vendor ON audit.vendor_id = vendor.vendor_id
	JOIN business_owner ON audit.business_owner_id = business_owner.business_owner_id
WHERE 
	audit.audit_status = 'In Progress'

-- Query 4: List Completed Audits: Show completed audits within a selected completion-date range.
-- Note: the range selection will have to be adjusted for Android studio as a selection variable
SELECT
	audit.audit_id
FROM audit
WHERE
	audit.audit_status = 'Completed'
	AND 
	audit.audit_completion_date BETWEEN '2026-06-01' AND '2026-10-01'

-- Query 5: Find Employee Assignments: List audits assigned to a selected Business Owner, IT Owner, or QA Auditor.
-- Note: the where statement may need to be adjusted for Android studio as a selection variable
SELECT 
	audit.audit_id,
	business_owner.business_owner,
	it_owner.it_owner,
	qa_auditor.qa_auditor
FROM audit
	JOIN business_owner ON audit.business_owner_id = business_owner.business_owner_id
	JOIN it_audit ON audit.audit_id = it_audit.audit_id
	JOIN it_owner ON it_audit.it_owner_id = it_owner.it_owner_id
	JOIN qa_audit ON audit.audit_id = qa_audit.audit_id
	JOIN qa_auditor ON qa_audit.qa_auditor_id = qa_auditor.qa_auditor_id
WHERE
	business_owner.business_owner = 'Rachel Adams'
	OR it_owner.it_owner = 'Rachel Adams'
	OR qa_auditor.qa_auditor = 'Rachel Adams'

-- Query 6: Find Missing Documents: Identify outstanding QA or IT documents and the employees responsible.
SELECT
	qa_audit.audit_id,
	qa_audit.qa_audit_missing_docs,
	it_audit.it_audit_missing_docs,
	it_owner.it_owner,
	qa_auditor.qa_auditor
FROM qa_audit
	JOIN it_audit ON qa_audit.audit_id = it_audit.audit_id
	JOIN it_owner ON it_audit.it_owner_id = it_owner.it_owner_id
	JOIN qa_auditor ON qa_audit.qa_auditor_id = qa_auditor.qa_auditor_id
WHERE
	qa_audit.qa_audit_missing_docs != 'None'
	OR it_audit.it_audit_missing_docs != 'None'
	

-- Query 7: Track Pending Questionnaires: List paper audits with questionnaires that have not been completed.
SELECT
	it_audit.audit_id,
	it_audit.it_paper_audit_questionnaire_status
FROM it_audit
WHERE it_audit.it_paper_audit_questionnaire_status != 'Completed' AND it_audit.it_audit_type = 'Paper'

-- Query 8: Find Pending IT Summaries: Identify paper audits with completed questionnaires but pending IT summaries.
SELECT
	it_audit.audit_id,
	it_audit.it_paper_audit_questionnaire_status,
	it_audit.it_audit_summary_status
FROM it_audit
WHERE it_audit.it_paper_audit_questionnaire_status = 'Completed'
	AND it_audit.it_audit_summary_status = 'Pending'
	AND it_audit.it_audit_type = 'Paper'

-- Query 9: List Upcoming Physical Audits: Show physical audits scheduled within a selected upcoming date range.
-- Note: The date range may have to be edited in Android studio to be user selectable
SELECT
	it_audit.audit_id,
	it_audit.it_physical_audit_schedule_date
FROM it_audit
WHERE it_audit.it_physical_audit_schedule_date BETWEEN '2026-08-01' AND '2026-10-01'
	AND it_audit.it_audit_type = 'Physical'

-- Query 10: Find Required Cybersecurity Remediation: List vendors requiring remediation, including RSI/DBI scores and assigned IT Owners.
SELECT 
	vendor.vendor_name,
	cyber_security_assessment.cyber_security_remediation,
	cyber_security_assessment.DBI,
	cyber_security_assessment.RSI,
	it_owner.it_owner
FROM vendor
	JOIN audit ON vendor.vendor_id = audit.vendor_id
	JOIN it_audit ON audit.audit_id = it_audit.audit_id
	JOIN cyber_security_assessment ON it_audit.it_audit_id = cyber_security_assessment.it_audit_id
	JOIN it_owner ON it_audit.it_owner_id = it_owner.it_owner_id
WHERE
	cyber_security_assessment.cyber_security_remediation = 'Required'

-- Query 11: Review Comments and Findings: Display audit-level comments and findings for a selected vendor or audit.
-- Note: placeholder values '' in where statement may need to be replaced with question marks for Android studio user selection
SELECT 
	audit.audit_id,
	audit.comments_findings,
	vendor.vendor_id,
	vendor.vendor_name
FROM audit
	JOIN vendor ON audit.vendor_id = vendor.vendor_id
WHERE vendor.vendor_id = 'V001' OR audit.audit_id = 'A001'

-- Query 12: Identify Long-Running Audits: Find ongoing audits exceeding a user-selected number of days.
-- Note: 30 is a placeholder for Android studio, will need to be replaced with a question mark
SELECT 
	audit.audit_id,
	audit.audit_start_date
FROM audit
WHERE audit.audit_status = 'In Progress'
	AND (julianday('now') - julianday(audit.audit_start_date)) > 30

-- Query 13: Summarize Audit Progress: Count audits by status and category, optionally filtered by start date.
-- User will need to be able to change the start date, can replace with question mark
SELECT 
	audit.audit_status,
	audit.audit_category,
	COUNT(*) AS audit_count
FROM audit
WHERE audit.audit_start_date >= '2026-01-01'
GROUP BY
	audit.audit_status,
	audit.audit_category
ORDER BY
	audit.audit_status,
	audit.audit_category

-- Query 14: Summarize Employee Workload: Count active audits for each employee by role, including zero assignments.
-- Note: I interpreted this as business owner employees.
SELECT
	business_owner.business_owner,
	COUNT(audit.audit_id) AS 'active_audits'
FROM business_owner
JOIN audit ON business_owner.business_owner_id = audit.business_owner_id AND audit.audit_status = 'In Progress'
GROUP BY business_owner.business_owner
	
-- Query 15: Calculate Completion Time: Report average audit duration by category for a selected completion-date range.
-- Note: between dates in where statement would need to be replaced with question marks for android studio 
SELECT
	AVG(julianday(audit.audit_completion_date) - julianday(audit.audit_start_date)) AS 'average_audit_duration',
	audit.audit_category
FROM audit
WHERE audit_completion_date BETWEEN '2026-08-01' AND '2026-10-01' AND audit.audit_status = 'Completed'
GROUP BY audit_category

-- Query 16: Find Record Inconsistencies: Flag missing or invalid dates and conflicts between overall audit status and review progress.
SELECT
	audit.audit_id,
	audit.audit_status,
	audit.audit_start_date,
	audit.audit_completion_date,
	qa_audit.qa_audit_status,
	it_audit.it_audit_summary_status
FROM audit
	JOIN qa_audit ON audit.audit_id = qa_audit.audit_id
	JOIN it_audit ON audit.audit_id = it_audit.audit_id
WHERE audit.audit_start_date IS NULL
	OR (audit.audit_status = 'Completed' AND audit.audit_completion_date IS NULL)
	OR audit.audit_completion_date < audit.audit_start_date
	OR (audit.audit_status = 'In Progress' AND audit.audit_completion_date IS NOT NULL)
	OR (audit.audit_status = 'Completed' AND qa_audit.qa_audit_status != 'Completed')
	OR (audit.audit_status = 'Completed' AND it_audit.it_audit_summary_status != 'Audit Summary Created')