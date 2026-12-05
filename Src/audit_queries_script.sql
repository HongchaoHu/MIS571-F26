-- 1. Search Vendors
SELECT v.vendor_id, v.vendor_name, v.vendor_contact, a.audit_status
FROM vendor v
LEFT JOIN audit a ON v.vendor_id = a.vendor_id
WHERE v.vendor_name = 'MedTech Solutions' OR v.vendor_id = 'V001';

-- 2. View Audit Details
SELECT a.audit_id, v.vendor_name, a.audit_start_date, a.audit_completion_date,
       b.business_owner, q.qa_auditor, io.it_owner, a.audit_status,
       qa.qa_audit_status, ia.it_audit_summary_status,
       cs.DBI, cs.RSI, a.comments_findings
FROM audit a
JOIN vendor v ON a.vendor_id = v.vendor_id
LEFT JOIN business_owner b ON a.business_owner_id = b.business_owner_id
LEFT JOIN qa_audit qa ON a.audit_id = qa.audit_id
LEFT JOIN qa_auditor q ON qa.qa_auditor_id = q.qa_auditor_id
LEFT JOIN it_audit ia ON a.audit_id = ia.audit_id
LEFT JOIN it_owner io ON ia.it_owner_id = io.it_owner_id
LEFT JOIN cyber_security_assessment cs ON ia.it_audit_id = cs.it_audit_id
WHERE a.audit_id = 'A001';

-- 3. List In-Progress Audits
SELECT a.audit_id, v.vendor_name, a.audit_start_date, b.business_owner
FROM audit a
JOIN vendor v ON a.vendor_id = v.vendor_id
LEFT JOIN business_owner b ON a.business_owner_id = b.business_owner_id
WHERE a.audit_status = 'In Progress';

-- 4. List Completed Audits
SELECT audit_id
FROM audit
WHERE audit_status = 'Completed'
  AND audit_completion_date BETWEEN '2026-06-01' AND '2026-10-01';

-- 5. Find Employee Assignments
SELECT a.audit_id, b.business_owner, io.it_owner, q.qa_auditor
FROM audit a
LEFT JOIN business_owner b ON a.business_owner_id = b.business_owner_id
LEFT JOIN qa_audit qa ON a.audit_id = qa.audit_id
LEFT JOIN qa_auditor q ON qa.qa_auditor_id = q.qa_auditor_id
LEFT JOIN it_audit ia ON a.audit_id = ia.audit_id
LEFT JOIN it_owner io ON ia.it_owner_id = io.it_owner_id;

-- 6. Find Missing Documents
SELECT qa.audit_id, qa.qa_audit_missing_docs, ia.it_audit_missing_docs,
       io.it_owner, q.qa_auditor
FROM qa_audit qa
LEFT JOIN it_audit ia ON qa.audit_id = ia.audit_id
LEFT JOIN it_owner io ON ia.it_owner_id = io.it_owner_id
LEFT JOIN qa_auditor q ON qa.qa_auditor_id = q.qa_auditor_id
WHERE LOWER(TRIM(COALESCE(qa.qa_audit_missing_docs, ''))) NOT IN ('', 'none', 'n/a')
   OR LOWER(TRIM(COALESCE(ia.it_audit_missing_docs, ''))) NOT IN ('', 'none', 'n/a');

-- 7. Track Pending Questionnaires
SELECT audit_id, it_paper_audit_questionnaire_status
FROM it_audit
WHERE it_audit_type = 'Paper'
  AND COALESCE(it_paper_audit_questionnaire_status, '') != 'Completed';

-- 8. Find Pending IT Summaries
SELECT audit_id, it_paper_audit_questionnaire_status, it_audit_summary_status
FROM it_audit
WHERE it_audit_type = 'Paper'
  AND it_paper_audit_questionnaire_status = 'Completed'
  AND it_audit_summary_status = 'Pending';

-- 9. List Physical Audits
SELECT audit_id, it_physical_audit_schedule_date
FROM it_audit
WHERE it_audit_type = 'Physical'
ORDER BY it_physical_audit_schedule_date;

-- 10. Find Required Cybersecurity Remediation
SELECT v.vendor_name, cs.cyber_security_remediation, cs.DBI, cs.RSI, io.it_owner
FROM vendor v
JOIN audit a ON v.vendor_id = a.vendor_id
JOIN it_audit ia ON a.audit_id = ia.audit_id
JOIN cyber_security_assessment cs ON ia.it_audit_id = cs.it_audit_id
JOIN it_owner io ON ia.it_owner_id = io.it_owner_id
WHERE LOWER(TRIM(cs.cyber_security_remediation)) = 'required';

-- 11. Review Comments and Findings
SELECT a.audit_id, a.comments_findings, v.vendor_id, v.vendor_name
FROM audit a
JOIN vendor v ON a.vendor_id = v.vendor_id
WHERE v.vendor_id = 'V001' OR a.audit_id = 'A001';

-- 12. Identify Long-Running Audits
SELECT audit_id, audit_start_date
FROM audit
WHERE audit_status = 'In Progress'
  AND (julianday('now') - julianday(audit_start_date)) > 30;

-- 13. Summarize Audit Progress
SELECT audit_status, audit_category, COUNT(*) AS audit_count
FROM audit
WHERE audit_start_date IS NOT NULL
GROUP BY audit_status, audit_category
ORDER BY audit_status, audit_category;

-- 14. Summarize Employee Workload
SELECT b.business_owner, COUNT(a.audit_id) AS active_audits
FROM business_owner b
LEFT JOIN audit a
  ON b.business_owner_id = a.business_owner_id
 AND a.audit_status = 'In Progress'
GROUP BY b.business_owner;

-- 15. Calculate Completion Time
SELECT ROUND(AVG(julianday(audit_completion_date) - julianday(audit_start_date)), 1)
       AS average_audit_duration,
       audit_category
FROM audit
WHERE audit_status = 'Completed'
  AND audit_start_date IS NOT NULL
  AND audit_completion_date IS NOT NULL
  AND audit_completion_date >= audit_start_date
GROUP BY audit_category;

-- 16. Find Record Inconsistencies
SELECT a.audit_id, a.audit_status, a.audit_start_date, a.audit_completion_date,
       qa.qa_audit_status, ia.it_audit_summary_status
FROM audit a
LEFT JOIN qa_audit qa ON a.audit_id = qa.audit_id
LEFT JOIN it_audit ia ON a.audit_id = ia.audit_id
WHERE a.audit_start_date IS NULL
   OR (a.audit_status = 'Completed' AND a.audit_completion_date IS NULL)
   OR a.audit_completion_date < a.audit_start_date
   OR (a.audit_status = 'In Progress' AND a.audit_completion_date IS NOT NULL)
   OR (a.audit_status = 'Completed' AND qa.qa_audit_status != 'Completed')
   OR (a.audit_status = 'Completed' AND ia.it_audit_summary_status != 'Audit Summary Created');
