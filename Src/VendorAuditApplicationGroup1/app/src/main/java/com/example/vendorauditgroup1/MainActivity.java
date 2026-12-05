
package com.example.vendorauditgroup1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {

    private SQLiteDatabase db;
    private LinearLayout results;
    private LinearLayout controls;

    private String currentPage = "dashboard";
    private String currentTable = null;
    private String currentSql = null;
    private String currentTitle = null;
    private String activeEditTable = null;

    private final String[] TABLES = {
            "vendor",
            "business_owner",
            "qa_auditor",
            "it_owner",
            "audit",
            "qa_audit",
            "it_audit",
            "cyber_security_assessment"
    };

    // ==========================================
    // ACTIVITY SETUP
    // ==========================================

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        setContentView(R.layout.activity_main);

        results = findViewById(R.id.results);
        controls = findViewById(R.id.controls);

        try {
            db = DatabaseManager.open(this);
        } catch (Exception ex) {
            new AlertDialog.Builder(this)
                    .setTitle("Database Error")
                    .setMessage(ex.getMessage())
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        findViewById(R.id.home)
                .setOnClickListener(v -> dashboard());

        findViewById(R.id.vendors)
                .setOnClickListener(v -> vendors());

        findViewById(R.id.reports)
                .setOnClickListener(v -> reports());

        findViewById(R.id.maintain)
                .setOnClickListener(v -> maintain());

        dashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db == null || results == null) {
            return;
        }

        switch (currentPage) {

            case "dashboard":
                dashboard();
                break;

            case "vendors":
                vendors();
                break;

            case "reports":
                reports();
                break;

            case "maintain":
                maintain();
                break;

            case "table":
                if (currentTable != null) {
                    tableScreen(currentTable);
                }
                break;

            case "pending":
                pendingAudits();
                break;

            case "subset":
                if (currentSql != null) {
                    pendingSubset(
                            currentTitle,
                            currentSql
                    );
                }
                break;

            case "query":
                if (currentSql != null) {
                    showQuery(
                            currentTitle,
                            currentSql
                    );
                }
                break;
        }
    }

    // ==========================================
    // BASIC UI HELPERS
    // ==========================================

    private void clear(String page) {
        currentPage = page;
        activeEditTable = null;

        controls.removeAllViews();
        results.removeAllViews();
    }

    private TextView text(
            String value,
            int size,
            boolean bold) {

        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.rgb(27, 50, 59));
        t.setPadding(12, 12, 12, 12);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    private void heading(String title) {
        results.addView(
                text(title, 21, true)
        );
    }

    private void button(
            LinearLayout container,
            String title,
            Runnable action) {

        Button b = new Button(this);
        b.setText(title);

        container.addView(b);

        b.setOnClickListener(
                v -> action.run()
        );
    }

    // ==========================================
    // TITLE CASE COLUMN LABELS
    // ==========================================

    private String formatColumnName(String column) {

        if (column == null || column.isEmpty()) {
            return "";
        }

        switch (column.toLowerCase(Locale.US)) {

            case "audit_id":
                return "Audit ID";

            case "vendor_id":
                return "Vendor ID";

            case "vendor_name":
                return "Vendor Name";

            case "vendor_contact":
                return "Vendor Contact";

            case "business_owner_id":
                return "Business Owner ID";

            case "business_owner":
                return "Business Owner";

            case "qa_auditor_id":
                return "QA Auditor ID";

            case "qa_auditor":
                return "QA Auditor";

            case "it_owner_id":
                return "IT Owner ID";

            case "it_owner":
                return "IT Owner";

            case "qa_audit_id":
                return "QA Audit ID";

            case "it_audit_id":
                return "IT Audit ID";

            case "cyber_security_assessment_id":
                return "Cyber Security Assessment ID";

            case "audit_category":
                return "Audit Category";

            case "audit_start_date":
                return "Audit Start Date";

            case "audit_status":
                return "Audit Status";

            case "audit_completion_date":
                return "Audit Completion Date";

            case "comments_findings":
                return "Comments / Findings";

            case "qa_audit_status":
                return "QA Audit Status";

            case "qa_audit_missing_docs":
                return "QA Audit Missing Documents";

            case "it_audit_type":
                return "IT Audit Type";

            case "it_physical_audit_schedule_date":
                return "IT Physical Audit Schedule Date";

            case "it_paper_audit_questionnaire_status":
                return "IT Paper Audit Questionnaire Status";

            case "it_audit_summary_status":
                return "IT Audit Summary Status";

            case "it_audit_missing_docs":
                return "IT Audit Missing Documents";

            case "cyber_security_assessment_type":
                return "Cyber Security Assessment Type";

            case "cyber_security_remediation":
                return "Cyber Security Remediation";

            case "days_in_progress":
                return "Days In Progress";

            case "completion_days":
                return "Completion Days";

            case "employee_role":
                return "Employee Role";

            case "employee_name":
                return "Employee Name";

            case "total_audits":
                return "Total Audits";

            case "pending_audits":
                return "Pending Audits";

            case "rsi":
                return "RSI";

            case "dbi":
                return "DBI";
        }

        String[] words =
                column.replace('_', ' ').split(" ");

        StringBuilder formatted = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            if (formatted.length() > 0) {
                formatted.append(" ");
            }

            String upper =
                    word.toUpperCase(Locale.US);

            if (upper.equals("ID") ||
                    upper.equals("QA") ||
                    upper.equals("IT") ||
                    upper.equals("RSI") ||
                    upper.equals("DBI")) {

                formatted.append(upper);

            } else {

                formatted.append(
                        word.substring(0, 1)
                                .toUpperCase(Locale.US)
                );

                formatted.append(
                        word.substring(1)
                                .toLowerCase(Locale.US)
                );
            }
        }

        return formatted.toString();
    }

    // ==========================================
    // DATABASE METRICS
    // ==========================================

    private String count(String sql) {

        try {
            String value =
                    DatabaseManager.scalar(db, sql);

            if (value == null ||
                    value.equalsIgnoreCase("null")) {
                return "N/A";
            }

            return value;

        } catch (Exception e) {
            return "N/A";
        }
    }

    private void metric(
            String label,
            String sql) {

        results.addView(
                text(
                        label + ": " + count(sql),
                        18,
                        true
                )
        );
    }

    // ==========================================
    // DASHBOARD
    // ==========================================

    private void dashboard() {

        clear("dashboard");

        heading("Audit Dashboard");

        metric(
                "Total Vendors",
                "SELECT COUNT(*) FROM vendor"
        );

        metric(
                "Total Audits",
                "SELECT COUNT(*) FROM audit"
        );

        metric(
                "Completed Audits",
                "SELECT COUNT(*) FROM audit " +
                        "WHERE audit_status='Completed'"
        );

        metric(
                "In Progress Audits",
                "SELECT COUNT(*) FROM audit " +
                        "WHERE audit_status='In Progress'"
        );

        metric(
                "Cyber Remediation Required",
                "SELECT COUNT(*) " +
                        "FROM cyber_security_assessment " +
                        "WHERE LOWER(TRIM(" +
                        "cyber_security_remediation))='required'"
        );

        metric(
                "Average Audit Completion Time (Days)",
                "SELECT COALESCE(ROUND(AVG(" +
                        "julianday(audit_completion_date)-" +
                        "julianday(audit_start_date)),1),0) " +
                        "FROM audit " +
                        "WHERE audit_status='Completed' " +
                        "AND audit_start_date IS NOT NULL " +
                        "AND audit_completion_date IS NOT NULL " +
                        "AND audit_completion_date>=audit_start_date"
        );

        button(
                results,
                "View Pending Audits",
                () -> pendingAudits()
        );
    }

    // ==========================================
    // VENDORS
    // ==========================================

    private void vendors() {

        clear("vendors");

        heading("Search Vendors");

        button(
                controls,
                "Add Vendor",
                () -> edit("vendor", null)
        );

        String sql =
                "SELECT v.vendor_id, v.vendor_name, " +
                        "v.vendor_contact, " +
                        "COALESCE((" +
                        "SELECT a.audit_status FROM audit a " +
                        "WHERE a.vendor_id=v.vendor_id " +
                        "ORDER BY a.audit_id DESC LIMIT 1" +
                        "), 'No Audit') AS audit_status " +
                        "FROM vendor v " +
                        "ORDER BY v.vendor_name";

        searchable(sql, false);
    }

    // ==========================================
    // REPORTS - FOUR REPORTS ONLY
    // ==========================================

    private void reports() {

        clear("reports");

        heading("Reports");

        results.addView(
                text(
                        "Reports for Vendor Audit Management",
                        14,
                        false
                )
        );

        for (int i = 0;
             i < QueryCatalog.NAMES.length;
             i++) {

            final int index = i;

            button(
                    results,
                    (i + 1) + ". " +
                            QueryCatalog.NAMES[i]
                                    .toUpperCase(Locale.US),
                    () -> {

                        if (index == 0) {

                            pendingAudits();

                        } else {

                            showQuery(
                                    QueryCatalog.NAMES[index],
                                    QueryCatalog.SQL[index]
                            );
                        }
                    }
            );
        }
    }

    // PENDING AUDITS

    private void pendingAudits() {

        clear("pending");

        heading("Pending Audits");


        button(
                controls,
                "Back to Reports",
                () -> reports()
        );

        String qaCount =
                "SELECT COUNT(*) FROM qa_audit qa " +
                        "JOIN audit a ON qa.audit_id=a.audit_id " +
                        "WHERE a.audit_status='In Progress' " +
                        "AND COALESCE(qa.qa_audit_status,'')" +
                        "<>'Completed'";

        String itCount =
                "SELECT COUNT(*) FROM it_audit ia " +
                        "JOIN audit a ON ia.audit_id=a.audit_id " +
                        "WHERE a.audit_status='In Progress' " +
                        "AND COALESCE(ia.it_audit_summary_status,'')" +
                        "<>'Audit Summary Created'";

        String cyberCount =
                "SELECT COUNT(*) " +
                        "FROM cyber_security_assessment " +
                        "WHERE LOWER(TRIM(" +
                        "cyber_security_remediation))='required'";

        button(
                controls,
                "QA Audits In Progress (" +
                        count(qaCount) + ")",
                () -> pendingSubset(
                        "QA Audits In Progress",
                        QueryCatalog.QA_PENDING
                )
        );

        button(
                controls,
                "IT Audits In Progress (" +
                        count(itCount) + ")",
                () -> pendingSubset(
                        "IT Audits In Progress",
                        QueryCatalog.IT_PENDING
                )
        );

        button(
                controls,
                "Cyber Remediation Required (" +
                        count(cyberCount) + ")",
                () -> pendingSubset(
                        "Cyber Remediation Required",
                        QueryCatalog.CYBER_REQUIRED
                )
        );

        searchable(
                QueryCatalog.PENDING,
                false
        );
    }

    // ==========================================
    // EDITABLE PENDING FILTERS

    private void pendingSubset(
            String title,
            String sql) {

        clear("subset");

        currentTitle = title;
        currentSql = sql;

        heading(title);

        results.addView(
                text(
                        "Tap any record to edit it.",
                        14,
                        false
                )
        );

        button(
                controls,
                "Back to Pending Audits",
                () -> pendingAudits()
        );

        searchable(sql, false);
    }

    // ==========================================
    // STANDARD REPORT VIEW
    // ==========================================

    private void showQuery(
            String title,
            String sql) {

        clear("query");

        currentTitle = title;
        currentSql = sql;

        heading(title);

        button(
                controls,
                "Back to Reports",
                () -> reports()
        );

        searchable(sql, false);
    }

    // ==========================================
    // TABLE DISPLAY NAMES
    // ==========================================

    private String displayTableName(String table) {

        switch (table) {

            case "vendor":
                return "Vendors";

            case "business_owner":
                return "Business Owners";

            case "qa_auditor":
                return "QA Auditors";

            case "it_owner":
                return "IT Owners";

            case "audit":
                return "Audits";

            case "qa_audit":
                return "QA Audits";

            case "it_audit":
                return "IT Audits";

            case "cyber_security_assessment":
                return "Cyber Security Assessments";

            default:
                return formatColumnName(table);
        }
    }

    // ==========================================
    // MAINTAIN DATABASE
    // ==========================================

    private void maintain() {

        clear("maintain");

        heading("Maintain Database Records");

        results.addView(
                text(
                        "Select a table to view, search, " +
                                "add, or edit records.",
                        14,
                        false
                )
        );

        for (String table : TABLES) {

            button(
                    results,
                    displayTableName(table)
                            .toUpperCase(Locale.US),
                    () -> tableScreen(table)
            );
        }
    }

    // ==========================================
    // MAINTAIN TABLE SCREEN
    // ==========================================

    private void tableScreen(String table) {

        clear("table");

        currentTable = table;
        activeEditTable = table;

        heading(displayTableName(table));

        button(
                controls,
                "Add New Record",
                () -> edit(table, null)
        );

        button(
                controls,
                "Back to Tables",
                () -> maintain()
        );

        results.addView(
                text(
                        "Tap a record to edit.",
                        14,
                        false
                )
        );

        String sql;

        if (table.equals("audit")) {

            sql =
                    "SELECT a.audit_id, v.vendor_name, " +
                            "b.business_owner, q.qa_auditor, " +
                            "io.it_owner, a.audit_category, " +
                            "qa.qa_audit_status, " +
                            "ia.it_audit_summary_status, " +
                            "cs.cyber_security_remediation, " +
                            "a.audit_status, a.audit_start_date, " +
                            "a.audit_completion_date, " +
                            "a.comments_findings " +
                            "FROM audit a " +
                            "JOIN vendor v " +
                            "ON a.vendor_id=v.vendor_id " +
                            "LEFT JOIN business_owner b " +
                            "ON a.business_owner_id=b.business_owner_id " +
                            "LEFT JOIN qa_audit qa " +
                            "ON a.audit_id=qa.audit_id " +
                            "LEFT JOIN qa_auditor q " +
                            "ON qa.qa_auditor_id=q.qa_auditor_id " +
                            "LEFT JOIN it_audit ia " +
                            "ON a.audit_id=ia.audit_id " +
                            "LEFT JOIN it_owner io " +
                            "ON ia.it_owner_id=io.it_owner_id " +
                            "LEFT JOIN cyber_security_assessment cs " +
                            "ON cs.it_audit_id=ia.it_audit_id " +
                            "ORDER BY a.audit_id";

        } else if (table.equals("qa_audit")) {

            sql =
                    "SELECT qa.qa_audit_id, v.vendor_name, " +
                            "q.qa_auditor, qa.qa_audit_status, " +
                            "qa.qa_audit_missing_docs " +
                            "FROM qa_audit qa " +
                            "JOIN audit a ON qa.audit_id=a.audit_id " +
                            "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                            "LEFT JOIN qa_auditor q " +
                            "ON qa.qa_auditor_id=q.qa_auditor_id " +
                            "ORDER BY qa.qa_audit_id";

        } else if (table.equals("it_audit")) {

            sql =
                    "SELECT ia.it_audit_id, v.vendor_name, " +
                            "io.it_owner, ia.it_audit_type, " +
                            "ia.it_physical_audit_schedule_date, " +
                            "ia.it_paper_audit_questionnaire_status, " +
                            "ia.it_audit_summary_status, " +
                            "ia.it_audit_missing_docs " +
                            "FROM it_audit ia " +
                            "JOIN audit a ON ia.audit_id=a.audit_id " +
                            "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                            "LEFT JOIN it_owner io " +
                            "ON ia.it_owner_id=io.it_owner_id " +
                            "ORDER BY ia.it_audit_id";

        } else if (
                table.equals("cyber_security_assessment")) {

            sql =
                    "SELECT cs.cyber_security_assessment_id, " +
                            "v.vendor_name, io.it_owner, " +
                            "cs.cyber_security_assessment_type, " +
                            "cs.RSI, cs.DBI, " +
                            "cs.cyber_security_remediation, " +
                            "a.audit_status " +
                            "FROM cyber_security_assessment cs " +
                            "JOIN it_audit ia " +
                            "ON cs.it_audit_id=ia.it_audit_id " +
                            "JOIN audit a ON ia.audit_id=a.audit_id " +
                            "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                            "LEFT JOIN it_owner io " +
                            "ON ia.it_owner_id=io.it_owner_id " +
                            "ORDER BY cs.cyber_security_assessment_id";

        } else {

            sql =
                    "SELECT * FROM " + table +
                            " ORDER BY " + primaryKey(table);
        }

        searchable(sql, true);
    }

    // ==========================================
    // PRIMARY KEYS
    // ==========================================

    private String primaryKey(String table) {

        switch (table) {

            case "vendor":
                return "vendor_id";

            case "business_owner":
                return "business_owner_id";

            case "qa_auditor":
                return "qa_auditor_id";

            case "it_owner":
                return "it_owner_id";

            case "audit":
                return "audit_id";

            case "qa_audit":
                return "qa_audit_id";

            case "it_audit":
                return "it_audit_id";

            default:
                return "cyber_security_assessment_id";
        }
    }

    // ==========================================
    // OPEN EDIT ACTIVITY
    // ==========================================

    private void edit(
            String table,
            String id) {

        Intent intent =
                new Intent(this, EditActivity.class);

        intent.putExtra("table", table);

        if (id != null) {
            intent.putExtra("id", id);
        }

        startActivity(intent);
    }

    // ==========================================
    // SEARCHABLE RESULTS
    // ==========================================

    private void searchable(
            String sql,
            boolean editable) {

        EditText search = new EditText(this);

        search.setSingleLine(true);

        search.setHint(
                "Search Vendor Name, ID, Status or Keyword"
        );

        controls.addView(search);

        search.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        results.removeAllViews();

                        if (currentPage.equals("vendors")) {

                            heading("Search Vendors");

                        } else if (
                                currentPage.equals("pending")) {

                            heading("Pending Audits");


                        } else if (
                                currentPage.equals("subset")) {

                            heading(currentTitle);

                            results.addView(
                                    text(
                                            "Tap any record to edit it.",
                                            14,
                                            false
                                    )
                            );

                        } else if (
                                currentPage.equals("table")) {

                            heading(
                                    displayTableName(currentTable)
                            );

                            results.addView(
                                    text(
                                            "Tap a record to edit.",
                                            14,
                                            false
                                    )
                            );

                        } else if (
                                currentPage.equals("query")) {

                            heading(currentTitle);
                        }

                        renderFiltered(
                                sql,
                                null,
                                editable,
                                s.toString()
                        );
                    }

                    @Override
                    public void afterTextChanged(
                            Editable e) {
                    }
                }
        );

        renderFiltered(
                sql,
                null,
                editable,
                ""
        );
    }

    // ==========================================
    // SEARCH MATCHING
    // ==========================================

    private boolean matches(
            Cursor c,
            String needle) {

        if (needle.isEmpty()) {
            return true;
        }

        for (int i = 0;
             i < c.getColumnCount();
             i++) {

            if (!c.isNull(i)) {

                String value =
                        c.getString(i)
                                .toLowerCase(Locale.US);

                if (value.contains(needle)) {
                    return true;
                }
            }
        }

        return false;
    }

    // ==========================================
    // DISPLAY QUERY RESULTS
    // ==========================================

    private void renderFiltered(
            String sql,
            String[] args,
            boolean editable,
            String searchText) {

        try (Cursor c = db.rawQuery(sql, args)) {

            String[] columns =
                    c.getColumnNames();

            String needle =
                    searchText == null
                            ? ""
                            : searchText
                            .toLowerCase(Locale.US)
                            .trim();

            int totalMatches = 0;

            // Count all matching records.
            while (c.moveToNext()) {

                if (matches(c, needle)) {
                    totalMatches++;
                }
            }

            results.addView(
                    text(
                            "Results: " +
                                    totalMatches +
                                    " Records",
                            15,
                            true
                    )
            );

            c.moveToPosition(-1);

            int displayed = 0;

            while (c.moveToNext() &&
                    displayed < 200) {

                if (!matches(c, needle)) {
                    continue;
                }

                StringBuilder row =
                        new StringBuilder();

                String editId = null;

                String pendingAuditId = null;
                String qaAuditId = null;
                String itAuditId = null;
                String cyberAssessmentId = null;

                for (int i = 0;
                     i < columns.length;
                     i++) {

                    String value =
                            c.isNull(i)
                                    ? "—"
                                    : c.getString(i);

                    String label =
                            formatColumnName(columns[i]);

                    row.append(label)
                            .append(": ")
                            .append(value)
                            .append("\n");

                    // Identify the record for editing.
                    if (columns[i].equals("audit_id")) {

                        pendingAuditId =
                                c.getString(i);
                    }

                    if (columns[i].equals("qa_audit_id")) {

                        qaAuditId =
                                c.getString(i);
                    }

                    if (columns[i].equals("it_audit_id")) {

                        itAuditId =
                                c.getString(i);
                    }

                    if (columns[i].equals(
                            "cyber_security_assessment_id")) {

                        cyberAssessmentId =
                                c.getString(i);
                    }

                    // Maintain page editing.
                    if (editable &&
                            activeEditTable != null &&
                            columns[i].equals(
                                    primaryKey(activeEditTable))) {

                        editId =
                                c.getString(i);
                    }
                }

                TextView item =
                        text(
                                row.toString().trim(),
                                14,
                                false
                        );

                item.setBackgroundColor(
                        displayed % 2 == 0
                                ? Color.WHITE
                                : Color.rgb(231, 242, 244)
                );

                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(
                                -1,
                                -2
                        );

                lp.bottomMargin = 7;

                results.addView(item, lp);

                final String selectedId = editId;
                final String selectedTable =
                        activeEditTable;

                final String selectedAuditId =
                        pendingAuditId;

                final String selectedQaId =
                        qaAuditId;

                final String selectedItId =
                        itAuditId;

                final String selectedCyberId =
                        cyberAssessmentId;

                // ==================================
                // EDIT MAINTAIN RECORDS
                // ==================================

                if (editable &&
                        selectedTable != null &&
                        selectedId != null) {

                    item.setOnClickListener(
                            v -> edit(
                                    selectedTable,
                                    selectedId
                            )
                    );

                    // ==================================
                    // EDIT PENDING AUDITS
                    // ==================================

                } else if (
                        currentPage.equals("pending") &&
                                selectedAuditId != null) {

                    item.setOnClickListener(
                            v -> edit(
                                    "audit",
                                    selectedAuditId
                            )
                    );

                    // ==================================
                    // EDIT QA AUDITS IN PROGRESS
                    // ==================================

                } else if (
                        currentPage.equals("subset") &&
                                "QA Audits In Progress"
                                        .equals(currentTitle) &&
                                selectedQaId != null) {

                    item.setOnClickListener(
                            v -> edit(
                                    "qa_audit",
                                    selectedQaId
                            )
                    );

                    // ==================================
                    // EDIT IT AUDITS IN PROGRESS
                    // ==================================

                } else if (
                        currentPage.equals("subset") &&
                                "IT Audits In Progress"
                                        .equals(currentTitle) &&
                                selectedItId != null) {

                    item.setOnClickListener(
                            v -> edit(
                                    "it_audit",
                                    selectedItId
                            )
                    );

                    // ==================================
                    // EDIT CYBER REMEDIATION
                    // ==================================

                } else if (
                        currentPage.equals("subset") &&
                                "Cyber Remediation Required"
                                        .equals(currentTitle) &&
                                selectedCyberId != null) {

                    item.setOnClickListener(
                            v -> edit(
                                    "cyber_security_assessment",
                                    selectedCyberId
                            )
                    );
                }

                displayed++;
            }

            if (displayed == 0) {

                results.addView(
                        text(
                                "No Matching Records.",
                                15,
                                false
                        )
                );
            }

            if (totalMatches > displayed) {

                results.addView(
                        text(
                                "Showing " +
                                        displayed +
                                        " of " +
                                        totalMatches +
                                        " Records",
                                13,
                                false
                        )
                );
            }

        } catch (Exception ex) {

            results.addView(
                    text(
                            "Query Error: " +
                                    ex.getMessage(),
                            15,
                            false
                    )
            );
        }
    }
}
