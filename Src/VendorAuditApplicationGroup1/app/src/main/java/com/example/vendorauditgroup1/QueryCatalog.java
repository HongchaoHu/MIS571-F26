
package com.example.vendorauditgroup1;

public final class QueryCatalog {

 public static final String[] NAMES = {
         "Pending Audits",
         "Completed Audits",
         "Employee Workload",
         "Missing Documents",
         "Search Vendor A001",
         "Audit Details A001",
         "Employee Assignments",
         "Pending IT Summaries",
         "Physical Audit Schedule",
         "Cyber Remediation Required",
         "Audit Comments and Findings",
         "Long-Running Audits",
         "Audit Progress Summary",
         "Average Completion Time",
         "Record Inconsistencies",
         "Pending Paper Questionnaires"
 };

 private static final String BASE =
         " FROM audit a " +
                 "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                 "LEFT JOIN business_owner b " +
                 "ON a.business_owner_id=b.business_owner_id " +
                 "LEFT JOIN qa_audit qa ON a.audit_id=qa.audit_id " +
                 "LEFT JOIN qa_auditor q " +
                 "ON qa.qa_auditor_id=q.qa_auditor_id " +
                 "LEFT JOIN it_audit ia ON a.audit_id=ia.audit_id " +
                 "LEFT JOIN it_owner io " +
                 "ON ia.it_owner_id=io.it_owner_id " +
                 "LEFT JOIN cyber_security_assessment cs " +
                 "ON cs.it_audit_id=ia.it_audit_id ";

 // REPORT 1: PENDING AUDITS
 public static final String PENDING =
         "SELECT a.audit_id, v.vendor_name, " +
                 "CASE WHEN a.audit_start_date IS NULL " +
                 "OR julianday(a.audit_start_date) IS NULL " +
                 "THEN NULL ELSE MAX(0, " +
                 "CAST(julianday('now')-" +
                 "julianday(a.audit_start_date) AS INTEGER)) " +
                 "END AS days_in_progress, " +
                 "q.qa_auditor, qa.qa_audit_status, " +
                 "io.it_owner, cs.cyber_security_remediation, " +
                 "ia.it_audit_summary_status, " +
                 "a.comments_findings, a.audit_status " +
                 BASE +
                 "WHERE a.audit_status='In Progress' " +
                 "ORDER BY a.audit_start_date";

 // REPORT 2: COMPLETED AUDITS
 public static final String COMPLETED =
         "SELECT a.audit_id, v.vendor_name, " +
                 "a.audit_category, " +
                 "ROUND(julianday(a.audit_completion_date)-" +
                 "julianday(a.audit_start_date),1) " +
                 "AS completion_days, a.audit_status " +
                 BASE +
                 "WHERE a.audit_status='Completed' " +
                 "ORDER BY a.audit_completion_date DESC";

 // REPORT 3: EMPLOYEE WORKLOAD
 public static final String WORKLOAD =
         "SELECT 'Business Owner' AS employee_role, " +
                 "b.business_owner AS employee_name, " +
                 "COUNT(a.audit_id) AS total_audits, " +
                 "SUM(CASE WHEN a.audit_status='In Progress' " +
                 "THEN 1 ELSE 0 END) AS pending_audits " +
                 "FROM business_owner b " +
                 "LEFT JOIN audit a " +
                 "ON a.business_owner_id=b.business_owner_id " +
                 "GROUP BY b.business_owner_id " +

                 "UNION ALL " +

                 "SELECT 'QA Auditor', q.qa_auditor, " +
                 "COUNT(a.audit_id), " +
                 "SUM(CASE WHEN a.audit_status='In Progress' " +
                 "THEN 1 ELSE 0 END) " +
                 "FROM qa_auditor q " +
                 "LEFT JOIN qa_audit qa " +
                 "ON qa.qa_auditor_id=q.qa_auditor_id " +
                 "LEFT JOIN audit a ON a.audit_id=qa.audit_id " +
                 "GROUP BY q.qa_auditor_id " +

                 "UNION ALL " +

                 "SELECT 'IT Owner', io.it_owner, " +
                 "COUNT(a.audit_id), " +
                 "SUM(CASE WHEN a.audit_status='In Progress' " +
                 "THEN 1 ELSE 0 END) " +
                 "FROM it_owner io " +
                 "LEFT JOIN it_audit ia " +
                 "ON ia.it_owner_id=io.it_owner_id " +
                 "LEFT JOIN audit a ON a.audit_id=ia.audit_id " +
                 "GROUP BY io.it_owner_id " +
                 "ORDER BY employee_role, employee_name";

 // REPORT 4: MISSING DOCUMENTS
 public static final String MISSING_DOCUMENTS =
         "SELECT v.vendor_name, io.it_owner, " +
                 "q.qa_auditor, " +
                 "CASE WHEN LOWER(TRIM(COALESCE(" +
                 "qa.qa_audit_missing_docs,''))) " +
                 "IN ('','none','n/a') THEN '' " +
                 "ELSE qa.qa_audit_missing_docs END " +
                 "AS qa_audit_missing_docs, " +
                 "CASE WHEN LOWER(TRIM(COALESCE(" +
                 "ia.it_audit_missing_docs,''))) " +
                 "IN ('','none','n/a') THEN '' " +
                 "ELSE ia.it_audit_missing_docs END " +
                 "AS it_audit_missing_docs, " +
                 "a.audit_status " +
                 BASE +
                 "WHERE LOWER(TRIM(COALESCE(" +
                 "qa.qa_audit_missing_docs,''))) " +
                 "NOT IN ('','none','n/a') " +
                 "OR LOWER(TRIM(COALESCE(" +
                 "ia.it_audit_missing_docs,''))) " +
                 "NOT IN ('','none','n/a') " +
                 "ORDER BY v.vendor_name";

 public static final String[] SQL = {
         PENDING,
         COMPLETED,
         WORKLOAD,
         MISSING_DOCUMENTS,
         "SELECT v.vendor_id, v.vendor_name, v.vendor_contact, " +
                 "COALESCE(a.audit_status,'No Audit') AS audit_status " +
                 "FROM vendor v LEFT JOIN audit a ON a.vendor_id=v.vendor_id " +
                 "WHERE v.vendor_name='MedTech Solutions' OR v.vendor_id='V001'",
         "SELECT a.audit_id, v.vendor_name, a.audit_start_date, " +
                 "a.audit_completion_date, b.business_owner, q.qa_auditor, " +
                 "io.it_owner, a.audit_status, qa.qa_audit_status, " +
                 "ia.it_audit_summary_status, cs.DBI, cs.RSI, " +
                 "a.comments_findings " +
                 "FROM audit a " +
                 "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                 "LEFT JOIN business_owner b ON a.business_owner_id=b.business_owner_id " +
                 "LEFT JOIN qa_audit qa ON a.audit_id=qa.audit_id " +
                 "LEFT JOIN qa_auditor q ON qa.qa_auditor_id=q.qa_auditor_id " +
                 "LEFT JOIN it_audit ia ON a.audit_id=ia.audit_id " +
                 "LEFT JOIN it_owner io ON ia.it_owner_id=io.it_owner_id " +
                 "LEFT JOIN cyber_security_assessment cs ON cs.it_audit_id=ia.it_audit_id " +
                 "WHERE a.audit_id='A001'",
         "SELECT a.audit_id, b.business_owner, io.it_owner, q.qa_auditor " +
                 "FROM audit a " +
                 "LEFT JOIN business_owner b ON a.business_owner_id=b.business_owner_id " +
                 "LEFT JOIN qa_audit qa ON a.audit_id=qa.audit_id " +
                 "LEFT JOIN qa_auditor q ON qa.qa_auditor_id=q.qa_auditor_id " +
                 "LEFT JOIN it_audit ia ON a.audit_id=ia.audit_id " +
                 "LEFT JOIN it_owner io ON ia.it_owner_id=io.it_owner_id " +
                 "ORDER BY a.audit_id",
         "SELECT ia.audit_id, ia.it_paper_audit_questionnaire_status, " +
                 "ia.it_audit_summary_status " +
                 "FROM it_audit ia " +
                 "WHERE ia.it_audit_type='Paper' " +
                 "AND ia.it_paper_audit_questionnaire_status='Completed' " +
                 "AND ia.it_audit_summary_status='Pending'",
         "SELECT ia.audit_id, ia.it_physical_audit_schedule_date " +
                 "FROM it_audit ia " +
                 "WHERE ia.it_audit_type='Physical' " +
                 "ORDER BY ia.it_physical_audit_schedule_date",
         "SELECT cs.cyber_security_assessment_id, " +
                 "v.vendor_name, io.it_owner, " +
                 "cs.cyber_security_remediation " +
                 BASE +
                 "WHERE LOWER(TRIM(cs.cyber_security_remediation))='required' " +
                 "ORDER BY v.vendor_name",
         "SELECT a.audit_id, a.comments_findings, v.vendor_id, v.vendor_name " +
                 "FROM audit a JOIN vendor v ON a.vendor_id=v.vendor_id " +
                 "WHERE v.vendor_id='V001' OR a.audit_id='A001'",
         "SELECT a.audit_id, a.audit_start_date " +
                 "FROM audit a " +
                 "WHERE a.audit_status='In Progress' " +
                 "AND (julianday('now')-julianday(a.audit_start_date))>30",
         "SELECT a.audit_status, a.audit_category, COUNT(*) AS audit_count " +
                 "FROM audit a " +
                 "WHERE a.audit_start_date IS NOT NULL " +
                 "GROUP BY a.audit_status, a.audit_category " +
                 "ORDER BY a.audit_status, a.audit_category",
         "SELECT ROUND(AVG(julianday(a.audit_completion_date)-" +
                 "julianday(a.audit_start_date)),1) AS average_audit_duration, " +
                 "a.audit_category " +
                 "FROM audit a " +
                 "WHERE a.audit_status='Completed' " +
                 "AND a.audit_start_date IS NOT NULL " +
                 "AND a.audit_completion_date IS NOT NULL " +
                 "AND a.audit_completion_date>=a.audit_start_date " +
                 "GROUP BY a.audit_category " +
                 "ORDER BY a.audit_category",
         "SELECT a.audit_id, a.audit_status, a.audit_start_date, " +
                 "a.audit_completion_date, qa.qa_audit_status, " +
                 "ia.it_audit_summary_status " +
                 "FROM audit a " +
                 "LEFT JOIN qa_audit qa ON qa.audit_id=a.audit_id " +
                 "LEFT JOIN it_audit ia ON ia.audit_id=a.audit_id " +
                 "WHERE a.audit_start_date IS NULL " +
                 "OR (a.audit_status='Completed' AND a.audit_completion_date IS NULL) " +
                 "OR a.audit_completion_date<a.audit_start_date " +
                 "OR (a.audit_status='In Progress' AND a.audit_completion_date IS NOT NULL) " +
                 "OR (a.audit_status='Completed' AND qa.qa_audit_status!='Completed') " +
                 "OR (a.audit_status='Completed' AND ia.it_audit_summary_status!='Audit Summary Created')",
         "SELECT ia.audit_id, ia.it_paper_audit_questionnaire_status " +
                 "FROM it_audit ia " +
                 "WHERE ia.it_audit_type='Paper' " +
                 "AND COALESCE(ia.it_paper_audit_questionnaire_status,'')!='Completed'"
 };

 // QA AUDITS IN PROGRESS
 public static final String QA_PENDING =
         "SELECT qa.qa_audit_id, v.vendor_name, " +
                 "q.qa_auditor, qa.qa_audit_status " +
                 BASE +
                 "WHERE a.audit_status='In Progress' " +
                 "AND COALESCE(qa.qa_audit_status,'')" +
                 "<>'Completed' " +
                 "AND qa.qa_audit_id IS NOT NULL " +
                 "ORDER BY v.vendor_name";

 // IT AUDITS IN PROGRESS
 public static final String IT_PENDING =
         "SELECT ia.it_audit_id, v.vendor_name, " +
                 "io.it_owner, ia.it_audit_summary_status, " +
                 "a.audit_status " +
                 BASE +
                 "WHERE a.audit_status='In Progress' " +
                 "AND COALESCE(ia.it_audit_summary_status,'')" +
                 "<>'Audit Summary Created' " +
                 "AND ia.it_audit_id IS NOT NULL " +
                 "ORDER BY v.vendor_name";

 // CYBER REMEDIATION REQUIRED
 public static final String CYBER_REQUIRED =
         "SELECT cs.cyber_security_assessment_id, " +
                 "v.vendor_name, io.it_owner, " +
                 "cs.cyber_security_remediation " +
                 BASE +
                 "WHERE LOWER(TRIM(" +
                 "cs.cyber_security_remediation))='required' " +
                 "ORDER BY v.vendor_name";

 private QueryCatalog() {
 }
}
