
package com.example.vendorauditgroup1;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class EditActivity extends Activity {

    private SQLiteDatabase db;
    private LinearLayout fields;
    private String table, id, pk;
    private boolean adding;

    private final LinkedHashMap<String, EditText> inputs =
            new LinkedHashMap<>();

    private final HashMap<String, String> types =
            new HashMap<>();

    private final HashMap<String, Spinner> spinners =
            new HashMap<>();

    private final HashMap<String, EditText> textFields =
            new HashMap<>();

    private final HashMap<String, ArrayList<String>> spinnerIds =
            new HashMap<>();

    private static final String[] TABLES = {
            "vendor", "business_owner", "qa_auditor",
            "it_owner", "audit", "qa_audit",
            "it_audit", "cyber_security_assessment"
    };

    private static final String[] IT_TYPES = {
            "Paper", "Physical"
    };

    private static final String[] CYBER_TYPES = {
            "Black Kite",
            "Security Questionnaire",
            "Vulnerability Assessment",
            "Risk Assessment",
            "Other"
    };

    private static final String[] REMEDIATION = {
            "Required", "Not Required", "Completed"
    };

    private static final String[] QA_STATUSES = {
            "In Progress", "Completed"
    };

    private static final String[] IT_STATUSES = {
            "Pending", "Audit Summary Created"
    };

    private static final String[] AUDIT_STATUSES = {
            "In Progress", "Completed"
    };

    private static final String[] CATEGORIES = {
            "Services and Data",
            "Software Provider",
            "SaaS Provider",
            "MSP",
            "Contract/Consulting"
    };

    // ==========================================
    // ACTIVITY SETUP
    // ==========================================

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        setContentView(R.layout.activity_edit);

        fields = findViewById(R.id.fields);

        table = getIntent().getStringExtra("table");
        id = getIntent().getStringExtra("id");

        adding = id == null || id.trim().isEmpty();

        if (table == null ||
                !Arrays.asList(TABLES).contains(table)) {
            finish();
            return;
        }

        try {
            db = DatabaseManager.open(this);
        } catch (Exception e) {
            error("Database Error: " + e.getMessage());
            return;
        }

        TextView title = findViewById(R.id.edit_title);

        title.setText(
                (adding ? "Add " : "Edit ") +
                        displayLabel(table)
        );

        if (table.equals("audit")) {
            setupAuditForm();

        } else if (table.equals("cyber_security_assessment")) {
            setupCyberForm();

        } else {
            setupGenericForm();
        }

        // DELETE BUTTON FOR EXISTING RECORDS
        if (!adding) {
            addDeleteButton();
        }

        findViewById(R.id.save).setOnClickListener(v -> {

            if (table.equals("audit")) {
                saveAudit();

            } else if (table.equals("cyber_security_assessment")) {
                saveCyber();

            } else {
                saveGeneric();
            }
        });
    }

    // ==========================================
    // TITLE CASE LABELS
    // ==========================================

    private String displayLabel(String column) {

        if (column == null) return "";

        if (column.equals("comments_findings")) {
            return "Comments / Findings";
        }

        String[] words = column.replace('_', ' ')
                .trim().split(" +");

        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) continue;

            if (result.length() > 0) {
                result.append(" ");
            }

            String upper = word.toUpperCase(Locale.US);

            if (upper.equals("ID") ||
                    upper.equals("QA") ||
                    upper.equals("IT") ||
                    upper.equals("RSI") ||
                    upper.equals("DBI")) {

                result.append(upper);

            } else {

                result.append(
                        Character.toUpperCase(word.charAt(0))
                );

                result.append(
                        word.substring(1)
                                .toLowerCase(Locale.US)
                );
            }
        }

        return result.toString();
    }

    // ==========================================
    // AUTOMATIC ID GENERATION
    // ==========================================

    private String nextCode(
            String tableName,
            String column,
            String prefix) {

        int next = 1;

        try (Cursor c = db.rawQuery(
                "SELECT MAX(CAST(SUBSTR(" + column +
                        ",2) AS INTEGER)) FROM " + tableName +
                        " WHERE " + column + " GLOB '" +
                        prefix + "[0-9]*'",
                null)) {

            if (c.moveToFirst() && !c.isNull(0)) {
                next = c.getInt(0) + 1;
            }
        }

        return String.format(
                Locale.US,
                "%s%03d",
                prefix,
                next
        );
    }

    private String generateVendorId() {
        return nextCode("vendor", "vendor_id", "V");
    }

    private String generateAuditId() {
        return nextCode("audit", "audit_id", "A");
    }

    private int nextInt(
            String tableName,
            String column) {

        try (Cursor c = db.rawQuery(
                "SELECT COALESCE(MAX(" + column +
                        "),0)+1 FROM " + tableName,
                null)) {

            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }

        return 1;
    }

    // ==========================================
    // CALENDAR POPUP FOR ALL DATE FIELDS
    // ==========================================

    private void enableCalendarPicker(EditText input) {

        input.setFocusable(false);
        input.setClickable(true);
        input.setCursorVisible(false);
        input.setHint("Tap to Select Date");

        input.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            String existing =
                    input.getText().toString().trim();

            if (existing.matches("\\d{4}-\\d{2}-\\d{2}")) {

                try {

                    String[] parts = existing.split("-");

                    calendar.set(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]) - 1,
                            Integer.parseInt(parts[2])
                    );

                } catch (Exception ignored) {
                }
            }

            DatePickerDialog picker =
                    new DatePickerDialog(
                            this,
                            (view, year, month, day) -> {

                                String selectedDate =
                                        String.format(
                                                Locale.US,
                                                "%04d-%02d-%02d",
                                                year,
                                                month + 1,
                                                day
                                        );

                                input.setText(selectedDate);
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );

            picker.setButton(
                    DatePickerDialog.BUTTON_NEUTRAL,
                    "Clear",
                    (dialog, which) -> input.setText("")
            );

            picker.show();
        });
    }

    // ==========================================
    // GENERIC ADD / EDIT FORM
    // ==========================================

    private void setupGenericForm() {

        HashMap<String, String> old = new HashMap<>();

        try (Cursor c = db.rawQuery(
                "PRAGMA table_info(" + table + ")",
                null)) {

            while (c.moveToNext()) {

                String column = c.getString(1);
                String type = c.getString(2);

                types.put(column, type);

                if (c.getInt(5) > 0) {
                    pk = column;
                }
            }
        }

        if (!adding) {
            old = loadRecord(table, pk, id);
        }

        try (Cursor c = db.rawQuery(
                "PRAGMA table_info(" + table + ")",
                null)) {

            while (c.moveToNext()) {

                String column = c.getString(1);
                String type = c.getString(2);

                String oldValue =
                        old.getOrDefault(column, "");

                if (column.equals("qa_audit_status")) {

                    choice(
                            column,
                            "QA Audit Status",
                            QA_STATUSES,
                            oldValue.isEmpty()
                                    ? "In Progress"
                                    : oldValue
                    );

                    continue;
                }

                if (column.equals("it_audit_summary_status")) {

                    choice(
                            column,
                            "IT Audit Summary Status",
                            IT_STATUSES,
                            oldValue.isEmpty()
                                    ? "Pending"
                                    : oldValue
                    );

                    continue;
                }

                if (column.equals("it_audit_type")) {

                    choice(
                            column,
                            "IT Audit Type",
                            IT_TYPES,
                            oldValue.isEmpty()
                                    ? "Paper"
                                    : oldValue
                    );

                    continue;
                }

                if (column.equals("qa_auditor_id") &&
                        table.equals("qa_audit")) {

                    dropdown(
                            column,
                            "QA Auditor",
                            "SELECT qa_auditor_id, qa_auditor " +
                                    "FROM qa_auditor ORDER BY qa_auditor",
                            oldValue,
                            "To Be Decided"
                    );

                    continue;
                }

                if (column.equals("it_owner_id") &&
                        table.equals("it_audit")) {

                    dropdown(
                            column,
                            "IT Owner",
                            "SELECT it_owner_id, it_owner " +
                                    "FROM it_owner ORDER BY it_owner",
                            oldValue,
                            "To Be Decided"
                    );

                    continue;
                }

                if (column.equals("audit_id") &&
                        (table.equals("qa_audit") ||
                                table.equals("it_audit"))) {

                    dropdown(
                            column,
                            "Vendor Name",
                            "SELECT a.audit_id, " +
                                    "v.vendor_name || ' - ' || a.audit_id " +
                                    "FROM audit a " +
                                    "JOIN vendor v " +
                                    "ON v.vendor_id=a.vendor_id " +
                                    "ORDER BY v.vendor_name",
                            oldValue,
                            null
                    );

                    continue;
                }

                label(displayLabel(column));

                EditText input = new EditText(this);

                input.setHint(displayLabel(column));

                input.setSingleLine(
                        !column.equals("qa_audit_missing_docs") &&
                                !column.equals("it_audit_missing_docs")
                );

                if (adding &&
                        table.equals("vendor") &&
                        column.equals("vendor_id")) {

                    oldValue = generateVendorId();
                }

                if (adding &&
                        column.equals(pk) &&
                        type.toUpperCase(Locale.US)
                                .contains("INT")) {

                    oldValue = String.valueOf(
                            nextInt(table, pk)
                    );
                }

                input.setText(oldValue);

                if (column.equals(pk)) {
                    input.setEnabled(false);
                }

                String upperType =
                        type.toUpperCase(Locale.US);

                if (upperType.contains("DECIMAL") ||
                        upperType.contains("REAL")) {

                    input.setInputType(
                            InputType.TYPE_CLASS_NUMBER |
                                    InputType.TYPE_NUMBER_FLAG_DECIMAL
                    );
                }

                fields.addView(input);
                inputs.put(column, input);

                if (column.toLowerCase(Locale.US)
                        .contains("date")) {

                    enableCalendarPicker(input);
                }
            }
        }

        note(
                "IDs are generated automatically. " +
                        "Tap any date field to select a date."
        );
    }

    // ==========================================
    // MAIN AUDIT FORM
    // ==========================================

    private void setupAuditForm() {

        HashMap<String, String> old =
                loadRecord("audit", "audit_id", id);

        EditText auditId = field(
                "audit_id",
                "Audit ID (Automatic)",
                adding ? generateAuditId() : id
        );

        auditId.setEnabled(false);

        dropdown(
                "vendor_id",
                "Vendor Name",
                "SELECT vendor_id, vendor_name " +
                        "FROM vendor ORDER BY vendor_name",
                old.getOrDefault("vendor_id", ""),
                "+ Add a New Vendor"
        );

        EditText newVendor = field(
                "new_vendor",
                "New Vendor Name",
                ""
        );

        EditText newContact = field(
                "new_contact",
                "New Vendor Contact (Optional)",
                ""
        );

        EditText newVendorId = field(
                "new_vendor_id",
                "Vendor ID (Automatic)",
                generateVendorId()
        );

        newVendorId.setEnabled(false);

        Spinner vendorSpinner =
                spinners.get("vendor_id");

        vendorSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long itemId) {

                        boolean isNew =
                                selectedId("vendor_id").isEmpty();

                        newVendor.setVisibility(
                                isNew ? View.VISIBLE : View.GONE
                        );

                        newContact.setVisibility(
                                isNew ? View.VISIBLE : View.GONE
                        );

                        newVendorId.setVisibility(
                                isNew ? View.VISIBLE : View.GONE
                        );
                    }
                }
        );

        dropdown(
                "business_owner_id",
                "Business Owner",
                "SELECT business_owner_id, business_owner " +
                        "FROM business_owner ORDER BY business_owner",
                old.getOrDefault("business_owner_id", ""),
                null
        );

        String qaId = adding ? "" : lookup(
                "SELECT qa_auditor_id FROM qa_audit " +
                        "WHERE audit_id=?",
                new String[]{id}
        );

        String itId = adding ? "" : lookup(
                "SELECT it_owner_id FROM it_audit " +
                        "WHERE audit_id=?",
                new String[]{id}
        );

        dropdown(
                "qa_auditor_id",
                "QA Auditor",
                "SELECT qa_auditor_id, qa_auditor " +
                        "FROM qa_auditor ORDER BY qa_auditor",
                qaId,
                "To Be Decided"
        );

        dropdown(
                "it_owner_id",
                "IT Owner",
                "SELECT it_owner_id, it_owner " +
                        "FROM it_owner ORDER BY it_owner",
                itId,
                "To Be Decided"
        );

        choice(
                "audit_category",
                "Audit Category",
                CATEGORIES,
                old.getOrDefault(
                        "audit_category",
                        "Services and Data"
                )
        );

        field(
                "audit_start_date",
                "Audit Start Date",
                old.getOrDefault("audit_start_date", "")
        );

        String qaStatus = adding
                ? "In Progress"
                : lookup(
                "SELECT qa_audit_status FROM qa_audit " +
                        "WHERE audit_id=?",
                new String[]{id}
        );

        String itStatus = adding
                ? "Pending"
                : lookup(
                "SELECT it_audit_summary_status " +
                        "FROM it_audit WHERE audit_id=?",
                new String[]{id}
        );

        choice(
                "qa_audit_status",
                "QA Audit Status",
                QA_STATUSES,
                qaStatus.isEmpty()
                        ? "In Progress"
                        : qaStatus
        );

        choice(
                "it_audit_summary_status",
                "IT Audit Summary Status",
                IT_STATUSES,
                itStatus.isEmpty()
                        ? "Pending"
                        : itStatus
        );

        // CYBER SECURITY REMEDIATION DROPDOWN
        String cyberStatus = adding
                ? "Not Required"
                : cyberStatusForAudit(id);

        choice(
                "cyber_security_remediation",
                "Cyber Security Remediation",
                REMEDIATION,
                cyberStatus.isEmpty()
                        ? "Not Required"
                        : normalizeRemediation(cyberStatus)
        );

        choice(
                "audit_status",
                "Audit Status",
                AUDIT_STATUSES,
                old.getOrDefault(
                        "audit_status",
                        "In Progress"
                )
        );

        field(
                "audit_completion_date",
                "Audit Completion Date",
                old.getOrDefault(
                        "audit_completion_date",
                        ""
                )
        );

        field(
                "comments_findings",
                "Comments / Findings",
                old.getOrDefault(
                        "comments_findings",
                        ""
                )
        );

        note(
                "To complete an audit, QA must be Completed, " +
                        "IT Summary must be Created, " +
                        "and Cyber Remediation must be " +
                        "Not Required or Completed."
        );
    }

    // ==========================================
    // CYBER SECURITY FORM
    // ==========================================

    private void setupCyberForm() {

        HashMap<String, String> old = loadRecord(
                "cyber_security_assessment",
                "cyber_security_assessment_id",
                id
        );

        EditText assessmentId = field(
                "cyber_security_assessment_id",
                "Cyber Security Assessment ID (Automatic)",
                adding
                        ? String.valueOf(
                        nextInt(
                                "cyber_security_assessment",
                                "cyber_security_assessment_id"
                        )
                )
                        : id
        );

        assessmentId.setEnabled(false);

        String vendorSql;

        if (adding) {

            vendorSql =
                    "SELECT ia.it_audit_id, " +
                            "v.vendor_name || ' - ' || a.audit_id " +
                            "FROM it_audit ia " +
                            "JOIN audit a ON ia.audit_id=a.audit_id " +
                            "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                            "LEFT JOIN cyber_security_assessment cs " +
                            "ON cs.it_audit_id=ia.it_audit_id " +
                            "WHERE cs.cyber_security_assessment_id IS NULL " +
                            "ORDER BY v.vendor_name";

        } else {

            vendorSql =
                    "SELECT ia.it_audit_id, " +
                            "v.vendor_name || ' - ' || a.audit_id " +
                            "FROM it_audit ia " +
                            "JOIN audit a ON ia.audit_id=a.audit_id " +
                            "JOIN vendor v ON a.vendor_id=v.vendor_id " +
                            "ORDER BY v.vendor_name";
        }

        dropdown(
                "it_audit_id",
                "Vendor Name",
                vendorSql,
                old.getOrDefault("it_audit_id", ""),
                null
        );

        String selectedItAudit =
                old.getOrDefault("it_audit_id", "");

        String ownerId = selectedItAudit.isEmpty()
                ? ""
                : lookup(
                "SELECT it_owner_id FROM it_audit " +
                        "WHERE it_audit_id=?",
                new String[]{selectedItAudit}
        );

        dropdown(
                "it_owner_id",
                "IT Owner",
                "SELECT it_owner_id, it_owner " +
                        "FROM it_owner ORDER BY it_owner",
                ownerId,
                "To Be Decided"
        );

        String linkedAudit = selectedItAudit.isEmpty()
                ? ""
                : lookup(
                "SELECT audit_id FROM it_audit " +
                        "WHERE it_audit_id=?",
                new String[]{selectedItAudit}
        );

        String status = linkedAudit.isEmpty()
                ? "In Progress"
                : lookup(
                "SELECT audit_status FROM audit " +
                        "WHERE audit_id=?",
                new String[]{linkedAudit}
        );

        choice(
                "audit_status",
                "Audit Status",
                AUDIT_STATUSES,
                status.isEmpty()
                        ? "In Progress"
                        : status
        );

        choice(
                "cyber_security_assessment_type",
                "Cyber Security Assessment Type",
                CYBER_TYPES,
                old.getOrDefault(
                        "cyber_security_assessment_type",
                        "Black Kite"
                )
        );

        field(
                "RSI",
                "RSI Score (0 to 1)",
                old.getOrDefault("RSI", "")
        ).setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        field(
                "DBI",
                "DBI Score (0 to 1)",
                old.getOrDefault("DBI", "")
        ).setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        choice(
                "cyber_security_remediation",
                "Cyber Security Remediation",
                REMEDIATION,
                normalizeRemediation(
                        old.getOrDefault(
                                "cyber_security_remediation",
                                "Not Required"
                        )
                )
        );

        Spinner vendorSpinner =
                spinners.get("it_audit_id");

        vendorSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long itemId) {

                        String itAuditId =
                                selectedId("it_audit_id");

                        if (itAuditId.isEmpty()) return;

                        String newOwner = lookup(
                                "SELECT it_owner_id FROM it_audit " +
                                        "WHERE it_audit_id=?",
                                new String[]{itAuditId}
                        );

                        setDropdownSelection(
                                "it_owner_id",
                                newOwner
                        );

                        String auditId = lookup(
                                "SELECT audit_id FROM it_audit " +
                                        "WHERE it_audit_id=?",
                                new String[]{itAuditId}
                        );

                        String newStatus = lookup(
                                "SELECT audit_status FROM audit " +
                                        "WHERE audit_id=?",
                                new String[]{auditId}
                        );

                        setChoiceSelection(
                                "audit_status",
                                newStatus.isEmpty()
                                        ? "In Progress"
                                        : newStatus
                        );
                    }
                }
        );

        note(
                "The IT Audit ID is linked automatically. " +
                        "Audit completion rules still apply."
        );
    }

    // ==========================================
    // UI HELPERS
    // ==========================================

    private void label(String title) {

        TextView t = new TextView(this);

        t.setText(title);
        t.setTextSize(14);
        t.setPadding(0, 16, 0, 4);

        fields.addView(t);
    }

    private void note(String message) {

        TextView t = new TextView(this);

        t.setText(message);
        t.setTextSize(13);
        t.setPadding(0, 20, 0, 20);

        fields.addView(t);
    }

    private EditText field(
            String key,
            String title,
            String initialValue) {

        label(title);

        EditText input = new EditText(this);

        input.setHint(title);

        input.setText(
                initialValue == null
                        ? ""
                        : initialValue
        );

        input.setSingleLine(
                !key.equals("comments_findings")
        );

        fields.addView(input);
        textFields.put(key, input);

        if (key.toLowerCase(Locale.US)
                .contains("date")) {

            enableCalendarPicker(input);
        }

        return input;
    }

    private void dropdown(
            String key,
            String title,
            String sql,
            String selected,
            String extra) {

        label(title);

        ArrayList<String> names = new ArrayList<>();
        ArrayList<String> ids = new ArrayList<>();

        if (extra != null) {
            names.add(extra);
            ids.add("");
        }

        try (Cursor c = db.rawQuery(sql, null)) {

            while (c.moveToNext()) {

                ids.add(c.getString(0));
                names.add(c.getString(1));
            }
        }

        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        names
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        fields.addView(spinner);

        int index = ids.indexOf(selected);

        if (index >= 0) {
            spinner.setSelection(index);
        }

        spinners.put(key, spinner);
        spinnerIds.put(key, ids);
    }

    private void choice(
            String key,
            String title,
            String[] options,
            String selected) {

        label(title);

        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        options
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        fields.addView(spinner);

        setSpinnerText(spinner, selected);

        spinners.put(key, spinner);
    }

    private void setSpinnerText(
            Spinner spinner,
            String selected) {

        if (spinner == null || selected == null) {
            return;
        }

        for (int i = 0; i < spinner.getCount(); i++) {

            if (selected.equalsIgnoreCase(
                    spinner.getItemAtPosition(i).toString()
            )) {

                spinner.setSelection(i);
                return;
            }
        }
    }

    private void setChoiceSelection(
            String key,
            String selected) {

        setSpinnerText(
                spinners.get(key),
                selected
        );
    }

    private void setDropdownSelection(
            String key,
            String selected) {

        Spinner spinner = spinners.get(key);
        ArrayList<String> ids = spinnerIds.get(key);

        if (spinner == null || ids == null) {
            return;
        }

        int index = ids.indexOf(selected);

        if (index >= 0) {
            spinner.setSelection(index);
        }
    }

    private String selectedId(String key) {

        Spinner spinner = spinners.get(key);
        ArrayList<String> ids = spinnerIds.get(key);

        if (spinner == null ||
                ids == null ||
                ids.isEmpty()) {

            return "";
        }

        int position =
                spinner.getSelectedItemPosition();

        if (position < 0 ||
                position >= ids.size()) {

            return "";
        }

        return ids.get(position);
    }

    private String selectedText(String key) {

        Spinner spinner = spinners.get(key);

        if (spinner == null ||
                spinner.getSelectedItem() == null) {

            return "";
        }

        return spinner.getSelectedItem().toString();
    }

    private String value(String key) {

        EditText input = textFields.get(key);

        return input == null
                ? ""
                : input.getText().toString().trim();
    }

    // ==========================================
    // DATABASE HELPERS
    // ==========================================

    private HashMap<String, String> loadRecord(
            String tableName,
            String column,
            String recordId) {

        HashMap<String, String> values =
                new HashMap<>();

        if (recordId == null) {
            return values;
        }

        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + tableName +
                        " WHERE " + column + "=?",
                new String[]{recordId})) {

            if (c.moveToFirst()) {

                for (int i = 0;
                     i < c.getColumnCount();
                     i++) {

                    values.put(
                            c.getColumnName(i),
                            c.isNull(i)
                                    ? ""
                                    : c.getString(i)
                    );
                }
            }
        }

        return values;
    }

    private String lookup(
            String sql,
            String[] args) {

        try (Cursor c = db.rawQuery(sql, args)) {

            if (c.moveToFirst() && !c.isNull(0)) {
                return c.getString(0);
            }
        }

        return "";
    }

    private void nullable(
            ContentValues cv,
            String column,
            String value) {

        if (value == null ||
                value.trim().isEmpty()) {

            cv.putNull(column);

        } else {

            cv.put(column, value.trim());
        }
    }

    private boolean validDate(String date) {

        if (date.isEmpty()) return true;

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    );

            format.setLenient(false);

            return format.format(
                    format.parse(date)
            ).equals(date);

        } catch (Exception e) {

            return false;
        }
    }

    private String normalizeRemediation(
            String text) {

        if (text == null) return "";

        if (text.equalsIgnoreCase("Not required")) {
            return "Not Required";
        }

        if (text.equalsIgnoreCase("Completed")) {
            return "Completed";
        }

        if (text.equalsIgnoreCase("Required")) {
            return "Required";
        }

        return text;
    }

    private boolean remediationComplete(
            String text) {

        return "Not Required".equalsIgnoreCase(text) ||
                "Completed".equalsIgnoreCase(text);
    }

    private String cyberStatusForAudit(
            String auditId) {

        return lookup(
                "SELECT cs.cyber_security_remediation " +
                        "FROM cyber_security_assessment cs " +
                        "JOIN it_audit ia " +
                        "ON cs.it_audit_id=ia.it_audit_id " +
                        "WHERE ia.audit_id=? LIMIT 1",
                new String[]{auditId}
        );
    }

    // ==========================================
    // AUDIT COMPLETION VALIDATION
    // ==========================================

    private String completionProblems(
            String auditId) {

        ArrayList<String> problems =
                new ArrayList<>();

        String qaStatus = lookup(
                "SELECT qa_audit_status FROM qa_audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        String qaOwner = lookup(
                "SELECT qa_auditor_id FROM qa_audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        String itStatus = lookup(
                "SELECT it_audit_summary_status FROM it_audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        String itOwner = lookup(
                "SELECT it_owner_id FROM it_audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        String remediation =
                cyberStatusForAudit(auditId);

        String completionDate = lookup(
                "SELECT audit_completion_date FROM audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        if (qaOwner.isEmpty()) {
            problems.add("Select a QA Auditor.");
        }

        if (!"Completed".equalsIgnoreCase(qaStatus)) {
            problems.add(
                    "QA Audit Status must be Completed."
            );
        }

        if (itOwner.isEmpty()) {
            problems.add("Select an IT Owner.");
        }

        if (!"Audit Summary Created"
                .equalsIgnoreCase(itStatus)) {

            problems.add(
                    "IT Audit Summary must be Created."
            );
        }

        if (!remediationComplete(remediation)) {

            problems.add(
                    "Cyber Security Remediation must be " +
                            "Not Required or Completed."
            );
        }

        if (completionDate.isEmpty()) {

            problems.add(
                    "Audit Completion Date is required."
            );
        }

        return android.text.TextUtils.join(
                "\n",
                problems
        );
    }

    private void validateCompletedAudit(
            String auditId) throws Exception {

        String status = lookup(
                "SELECT audit_status FROM audit " +
                        "WHERE audit_id=?",
                new String[]{auditId}
        );

        if (!"Completed".equalsIgnoreCase(status)) {
            return;
        }

        String problems =
                completionProblems(auditId);

        if (!problems.isEmpty()) {

            throw new Exception(
                    "Audit cannot be Completed:\n" +
                            problems
            );
        }
    }

    // ==========================================
    // SAVE MAIN AUDIT
    // ==========================================

    private void saveAudit() {

        String start = value("audit_start_date");
        String end = value("audit_completion_date");

        if (!validDate(start) ||
                !validDate(end)) {

            error(
                    "Select valid dates from the calendar."
            );

            return;
        }

        if (!start.isEmpty() &&
                !end.isEmpty() &&
                end.compareTo(start) < 0) {

            error(
                    "Audit Completion Date cannot be " +
                            "before Audit Start Date."
            );

            return;
        }

        String status =
                selectedText("audit_status");

        String qaOwner =
                selectedId("qa_auditor_id");

        String itOwner =
                selectedId("it_owner_id");

        if ("Completed".equals(status) &&
                end.isEmpty()) {

            error(
                    "Audit Completion Date is required " +
                            "for Completed audits."
            );

            return;
        }

        String vendorId =
                selectedId("vendor_id");

        if (vendorId.isEmpty() &&
                value("new_vendor").isEmpty()) {

            error("Enter a Vendor Name.");
            return;
        }

        String businessOwner =
                selectedId("business_owner_id");

        if (businessOwner.isEmpty()) {

            error("Select a Business Owner.");
            return;
        }

        if (!adding) {

            String existingQa = lookup(
                    "SELECT qa_audit_id FROM qa_audit " +
                            "WHERE audit_id=?",
                    new String[]{id}
            );

            String existingIt = lookup(
                    "SELECT it_audit_id FROM it_audit " +
                            "WHERE audit_id=?",
                    new String[]{id}
            );

            if (!existingQa.isEmpty() &&
                    qaOwner.isEmpty()) {

                error(
                        "An existing QA Audit requires " +
                                "a QA Auditor."
                );

                return;
            }

            if (!existingIt.isEmpty() &&
                    itOwner.isEmpty()) {

                error(
                        "An existing IT Audit requires " +
                                "an IT Owner."
                );

                return;
            }
        }

        db.beginTransaction();

        try {

            String auditId =
                    adding ? generateAuditId() : id;

            if (vendorId.isEmpty()) {

                String existingVendor = lookup(
                        "SELECT vendor_id FROM vendor " +
                                "WHERE LOWER(vendor_name)=LOWER(?) " +
                                "LIMIT 1",
                        new String[]{
                                value("new_vendor")
                        }
                );

                if (!existingVendor.isEmpty()) {

                    vendorId = existingVendor;

                } else {

                    vendorId = generateVendorId();

                    ContentValues vendor =
                            new ContentValues();

                    vendor.put(
                            "vendor_id",
                            vendorId
                    );

                    vendor.put(
                            "vendor_name",
                            value("new_vendor")
                    );

                    nullable(
                            vendor,
                            "vendor_contact",
                            value("new_contact")
                    );

                    db.insertOrThrow(
                            "vendor",
                            null,
                            vendor
                    );
                }
            }

            ContentValues audit =
                    new ContentValues();

            audit.put("vendor_id", vendorId);

            audit.put(
                    "business_owner_id",
                    Integer.parseInt(businessOwner)
            );

            audit.put(
                    "audit_category",
                    selectedText("audit_category")
            );

            nullable(
                    audit,
                    "audit_start_date",
                    start
            );

            audit.put(
                    "audit_status",
                    status
            );

            nullable(
                    audit,
                    "audit_completion_date",
                    end
            );

            nullable(
                    audit,
                    "comments_findings",
                    value("comments_findings")
            );

            if (adding) {

                audit.put("audit_id", auditId);

                db.insertOrThrow(
                        "audit",
                        null,
                        audit
                );

            } else {

                int updated = db.update(
                        "audit",
                        audit,
                        "audit_id=?",
                        new String[]{auditId}
                );

                if (updated != 1) {

                    throw new Exception(
                            "Audit record not found."
                    );
                }
            }

            // SAVE QA AUDIT

            String qaAuditId = lookup(
                    "SELECT qa_audit_id FROM qa_audit " +
                            "WHERE audit_id=?",
                    new String[]{auditId}
            );

            if (!qaOwner.isEmpty()) {

                ContentValues qa =
                        new ContentValues();

                qa.put(
                        "qa_auditor_id",
                        Integer.parseInt(qaOwner)
                );

                qa.put(
                        "qa_audit_status",
                        selectedText("qa_audit_status")
                );

                if (qaAuditId.isEmpty()) {

                    qa.put(
                            "qa_audit_id",
                            nextInt(
                                    "qa_audit",
                                    "qa_audit_id"
                            )
                    );

                    qa.put("audit_id", auditId);

                    db.insertOrThrow(
                            "qa_audit",
                            null,
                            qa
                    );

                } else {

                    db.update(
                            "qa_audit",
                            qa,
                            "qa_audit_id=?",
                            new String[]{qaAuditId}
                    );
                }
            }

            // SAVE IT AUDIT

            String itAuditId = lookup(
                    "SELECT it_audit_id FROM it_audit " +
                            "WHERE audit_id=?",
                    new String[]{auditId}
            );

            if (!itOwner.isEmpty()) {

                ContentValues it =
                        new ContentValues();

                it.put(
                        "it_owner_id",
                        Integer.parseInt(itOwner)
                );

                it.put(
                        "it_audit_summary_status",
                        selectedText(
                                "it_audit_summary_status"
                        )
                );

                if (itAuditId.isEmpty()) {

                    it.put(
                            "it_audit_id",
                            nextInt(
                                    "it_audit",
                                    "it_audit_id"
                            )
                    );

                    it.put("audit_id", auditId);
                    it.put("it_audit_type", "Paper");

                    db.insertOrThrow(
                            "it_audit",
                            null,
                            it
                    );

                } else {

                    db.update(
                            "it_audit",
                            it,
                            "it_audit_id=?",
                            new String[]{itAuditId}
                    );
                }
            }

            // SAVE CYBER SECURITY REMEDIATION

            String cyberRemediation =
                    selectedText(
                            "cyber_security_remediation"
                    );

            String linkedItAuditId = lookup(
                    "SELECT it_audit_id FROM it_audit " +
                            "WHERE audit_id=? LIMIT 1",
                    new String[]{auditId}
            );

            if (!linkedItAuditId.isEmpty()) {

                String existingCyberId = lookup(
                        "SELECT cyber_security_assessment_id " +
                                "FROM cyber_security_assessment " +
                                "WHERE it_audit_id=? LIMIT 1",
                        new String[]{linkedItAuditId}
                );

                ContentValues cyberValues =
                        new ContentValues();

                cyberValues.put(
                        "cyber_security_remediation",
                        cyberRemediation
                );

                if (!existingCyberId.isEmpty()) {

                    db.update(
                            "cyber_security_assessment",
                            cyberValues,
                            "cyber_security_assessment_id=?",
                            new String[]{existingCyberId}
                    );

                } else {

                    cyberValues.put(
                            "cyber_security_assessment_id",
                            nextInt(
                                    "cyber_security_assessment",
                                    "cyber_security_assessment_id"
                            )
                    );

                    cyberValues.put(
                            "it_audit_id",
                            Integer.parseInt(
                                    linkedItAuditId
                            )
                    );

                    cyberValues.put(
                            "cyber_security_assessment_type",
                            "Not Specified"
                    );

                    db.insertOrThrow(
                            "cyber_security_assessment",
                            null,
                            cyberValues
                    );
                }

            } else if ("Completed".equals(status)) {

                throw new Exception(
                        "Assign an IT Owner before " +
                                "completing the audit."
                );
            }

            validateCompletedAudit(auditId);

            db.setTransactionSuccessful();

            Toast.makeText(
                    this,
                    "Audit Saved Successfully",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } catch (Exception e) {

            error(
                    "Save Failed: " +
                            e.getMessage()
            );

        } finally {

            db.endTransaction();
        }
    }

    // ==========================================
    // SAVE CYBER SECURITY ASSESSMENT
    // ==========================================

    private void saveCyber() {

        String itAuditId =
                selectedId("it_audit_id");

        if (itAuditId.isEmpty()) {

            error("Select a Vendor Name.");
            return;
        }

        String owner =
                selectedId("it_owner_id");

        if (owner.isEmpty()) {

            error("Select an IT Owner.");
            return;
        }

        double rsi;
        double dbi;

        try {

            rsi = Double.parseDouble(value("RSI"));
            dbi = Double.parseDouble(value("DBI"));

        } catch (NumberFormatException e) {

            error(
                    "Enter valid RSI and DBI scores."
            );

            return;
        }

        if (rsi < 0 || rsi > 1 ||
                dbi < 0 || dbi > 1) {

            error(
                    "RSI and DBI must be between 0 and 1."
            );

            return;
        }

        String auditId = lookup(
                "SELECT audit_id FROM it_audit " +
                        "WHERE it_audit_id=?",
                new String[]{itAuditId}
        );

        if (auditId.isEmpty()) {

            error("Linked Audit not found.");
            return;
        }

        String status =
                selectedText("audit_status");

        db.beginTransaction();

        try {

            ContentValues cyber =
                    new ContentValues();

            cyber.put(
                    "it_audit_id",
                    Integer.parseInt(itAuditId)
            );

            cyber.put(
                    "cyber_security_assessment_type",
                    selectedText(
                            "cyber_security_assessment_type"
                    )
            );

            cyber.put("RSI", rsi);
            cyber.put("DBI", dbi);

            cyber.put(
                    "cyber_security_remediation",
                    selectedText(
                            "cyber_security_remediation"
                    )
            );

            if (adding) {

                cyber.put(
                        "cyber_security_assessment_id",
                        nextInt(
                                "cyber_security_assessment",
                                "cyber_security_assessment_id"
                        )
                );

                db.insertOrThrow(
                        "cyber_security_assessment",
                        null,
                        cyber
                );

            } else {

                int updated = db.update(
                        "cyber_security_assessment",
                        cyber,
                        "cyber_security_assessment_id=?",
                        new String[]{id}
                );

                if (updated != 1) {

                    throw new Exception(
                            "Cyber Security Assessment not found."
                    );
                }
            }

            ContentValues it =
                    new ContentValues();

            it.put(
                    "it_owner_id",
                    Integer.parseInt(owner)
            );

            db.update(
                    "it_audit",
                    it,
                    "it_audit_id=?",
                    new String[]{itAuditId}
            );

            ContentValues audit =
                    new ContentValues();

            audit.put(
                    "audit_status",
                    status
            );

            db.update(
                    "audit",
                    audit,
                    "audit_id=?",
                    new String[]{auditId}
            );

            validateCompletedAudit(auditId);

            db.setTransactionSuccessful();

            Toast.makeText(
                    this,
                    "Cyber Security Assessment Saved",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } catch (Exception e) {

            error(
                    "Save Failed: " +
                            e.getMessage()
            );

        } finally {

            db.endTransaction();
        }
    }

    // ==========================================
    // SAVE GENERIC RECORDS
    // ==========================================

    private void saveGeneric() {

        ContentValues cv =
                new ContentValues();

        String relatedAuditId = "";

        if (table.equals("qa_audit") ||
                table.equals("it_audit")) {

            relatedAuditId =
                    selectedId("audit_id");

            if (relatedAuditId.isEmpty()) {

                error(
                        "Select a Vendor Name / Audit."
                );

                return;
            }
        }

        if (table.equals("qa_audit") &&
                selectedId("qa_auditor_id").isEmpty()) {

            error(
                    "Select a QA Auditor before saving."
            );

            return;
        }

        if (table.equals("it_audit") &&
                selectedId("it_owner_id").isEmpty()) {

            error(
                    "Select an IT Owner before saving."
            );

            return;
        }

        db.beginTransaction();

        try {

            if (table.equals("qa_audit")) {

                cv.put(
                        "audit_id",
                        relatedAuditId
                );

                cv.put(
                        "qa_auditor_id",
                        Integer.parseInt(
                                selectedId("qa_auditor_id")
                        )
                );

                cv.put(
                        "qa_audit_status",
                        selectedText("qa_audit_status")
                );
            }

            if (table.equals("it_audit")) {

                cv.put(
                        "audit_id",
                        relatedAuditId
                );

                cv.put(
                        "it_owner_id",
                        Integer.parseInt(
                                selectedId("it_owner_id")
                        )
                );

                cv.put(
                        "it_audit_type",
                        selectedText("it_audit_type")
                );

                cv.put(
                        "it_audit_summary_status",
                        selectedText(
                                "it_audit_summary_status"
                        )
                );
            }

            for (Map.Entry<String, EditText> entry :
                    inputs.entrySet()) {

                String column =
                        entry.getKey();

                String textValue =
                        entry.getValue()
                                .getText()
                                .toString()
                                .trim();

                String type =
                        types.get(column)
                                .toUpperCase(Locale.US);

                if (!adding &&
                        column.equals(pk)) {

                    continue;
                }

                if (column.toLowerCase(Locale.US)
                        .contains("date") &&
                        !validDate(textValue)) {

                    throw new Exception(
                            "Invalid Date: " +
                                    displayLabel(column)
                    );
                }

                if (adding &&
                        table.equals("vendor") &&
                        column.equals("vendor_id")) {

                    cv.put(
                            "vendor_id",
                            generateVendorId()
                    );

                    continue;
                }

                if (adding &&
                        column.equals(pk) &&
                        type.contains("INT")) {

                    cv.put(
                            column,
                            nextInt(table, pk)
                    );

                    continue;
                }

                if (textValue.isEmpty()) {

                    cv.putNull(column);

                } else if (type.contains("INT")) {

                    cv.put(
                            column,
                            Integer.parseInt(textValue)
                    );

                } else if (type.contains("DECIMAL") ||
                        type.contains("REAL")) {

                    cv.put(
                            column,
                            Double.parseDouble(textValue)
                    );

                } else {

                    cv.put(column, textValue);
                }
            }

            if (table.equals("vendor")) {

                EditText vendorName =
                        inputs.get("vendor_name");

                if (vendorName == null ||
                        vendorName.getText()
                                .toString()
                                .trim()
                                .isEmpty()) {

                    throw new Exception(
                            "Vendor Name is required."
                    );
                }
            }

            if (!adding &&
                    (table.equals("qa_audit") ||
                            table.equals("it_audit"))) {

                String previousAudit = lookup(
                        "SELECT audit_id FROM " + table +
                                " WHERE " + pk + "=?",
                        new String[]{id}
                );

                if (!previousAudit.equals(
                        relatedAuditId)) {

                    throw new Exception(
                            "Changing the linked Audit " +
                                    "is not supported while editing."
                    );
                }
            }

            if (adding) {

                db.insertOrThrow(
                        table,
                        null,
                        cv
                );

            } else {

                int updated = db.update(
                        table,
                        cv,
                        pk + "=?",
                        new String[]{id}
                );

                if (updated != 1) {

                    throw new Exception(
                            "Record not found."
                    );
                }
            }

            if (table.equals("qa_audit") ||
                    table.equals("it_audit")) {

                validateCompletedAudit(
                        relatedAuditId
                );
            }

            db.setTransactionSuccessful();

            Toast.makeText(
                    this,
                    "Record Saved Successfully",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } catch (Exception e) {

            error(
                    "Save Failed: " +
                            e.getMessage()
            );

        } finally {

            db.endTransaction();
        }
    }

    // ==========================================
    // DELETE BUTTON
    // ==========================================

    private void addDeleteButton() {

        Button deleteButton =
                new Button(this);

        deleteButton.setText("DELETE RECORD");

        deleteButton.setTextColor(
                Color.WHITE
        );

        deleteButton.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.rgb(190, 40, 40)
                )
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = 24;
        params.bottomMargin = 16;

        fields.addView(
                deleteButton,
                params
        );

        deleteButton.setOnClickListener(
                v -> confirmDelete()
        );
    }

    // ==========================================
    // DELETE CONFIRMATION
    // ==========================================

    private void confirmDelete() {

        String message;

        if (table.equals("audit")) {

            message =
                    "Are you sure you want to delete Audit " +
                            id + "?\n\n" +
                            "This will permanently delete:\n" +
                            "• Main Audit\n" +
                            "• Linked QA Audit\n" +
                            "• Linked IT Audit\n" +
                            "• Linked Cyber Security Assessment\n\n" +
                            "This action cannot be undone.";

        } else if (table.equals("vendor")) {

            message =
                    "Are you sure you want to delete " +
                            "this Vendor?\n\n" +
                            "This will permanently delete:\n" +
                            "• Vendor Record\n" +
                            "• All Audits for this Vendor\n" +
                            "• Related QA Audits\n" +
                            "• Related IT Audits\n" +
                            "• Related Cyber Security Assessments\n\n" +
                            "This action cannot be undone.";

        } else if (table.equals("it_audit")) {

            message =
                    "Delete this IT Audit?\n\n" +
                            "Its linked Cyber Security Assessment " +
                            "will also be deleted.\n\n" +
                            "The main Audit will remain.\n\n" +
                            "This action cannot be undone.";

        } else {

            message =
                    "Are you sure you want to delete " +
                            "this " + displayLabel(table) +
                            " record?\n\n" +
                            "This action cannot be undone.";
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage(message)
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .setPositiveButton(
                        "Delete Permanently",
                        (dialog, which) -> deleteRecord()
                )
                .show();
    }

    // ==========================================
    // DELETE AUDIT AND ALL LINKED RECORDS
    // ==========================================

    private void deleteAuditTree(
            String auditId) {

        // DELETE CYBER SECURITY ASSESSMENTS FIRST

        db.delete(
                "cyber_security_assessment",
                "it_audit_id IN (" +
                        "SELECT it_audit_id FROM it_audit " +
                        "WHERE audit_id=?)",
                new String[]{auditId}
        );

        // DELETE QA AUDITS

        db.delete(
                "qa_audit",
                "audit_id=?",
                new String[]{auditId}
        );

        // DELETE IT AUDITS

        db.delete(
                "it_audit",
                "audit_id=?",
                new String[]{auditId}
        );

        // DELETE MAIN AUDIT

        db.delete(
                "audit",
                "audit_id=?",
                new String[]{auditId}
        );
    }

    // ==========================================
    // DELETE VENDOR AND ALL ITS AUDITS
    // ==========================================

    private void deleteVendorTree(
            String vendorId) {

        ArrayList<String> auditIds =
                new ArrayList<>();

        try (Cursor cursor = db.rawQuery(
                "SELECT audit_id FROM audit " +
                        "WHERE vendor_id=?",
                new String[]{vendorId})) {

            while (cursor.moveToNext()) {

                auditIds.add(
                        cursor.getString(0)
                );
            }
        }

        // DELETE ALL AUDITS BELONGING TO VENDOR

        for (String auditId : auditIds) {

            deleteAuditTree(auditId);
        }

        // DELETE VENDOR LAST

        db.delete(
                "vendor",
                "vendor_id=?",
                new String[]{vendorId}
        );
    }

    // ==========================================
    // DELETE SELECTED RECORD
    // ==========================================

    private void deleteRecord() {

        if (adding ||
                id == null ||
                db == null) {

            error(
                    "No existing record selected."
            );

            return;
        }

        db.beginTransaction();

        try {

            int deleted = 0;

            switch (table) {

                case "audit":

                    if (lookup(
                            "SELECT audit_id FROM audit " +
                                    "WHERE audit_id=?",
                            new String[]{id}
                    ).isEmpty()) {

                        throw new Exception(
                                "Audit record not found."
                        );
                    }

                    deleteAuditTree(id);

                    deleted = 1;

                    break;

                case "vendor":

                    if (lookup(
                            "SELECT vendor_id FROM vendor " +
                                    "WHERE vendor_id=?",
                            new String[]{id}
                    ).isEmpty()) {

                        throw new Exception(
                                "Vendor record not found."
                        );
                    }

                    deleteVendorTree(id);

                    deleted = 1;

                    break;

                case "it_audit":

                    // DELETE LINKED CYBER ASSESSMENT

                    db.delete(
                            "cyber_security_assessment",
                            "it_audit_id=?",
                            new String[]{id}
                    );

                    // DELETE IT AUDIT

                    deleted = db.delete(
                            "it_audit",
                            "it_audit_id=?",
                            new String[]{id}
                    );

                    break;

                case "qa_audit":

                    deleted = db.delete(
                            "qa_audit",
                            "qa_audit_id=?",
                            new String[]{id}
                    );

                    break;

                case "cyber_security_assessment":

                    deleted = db.delete(
                            "cyber_security_assessment",
                            "cyber_security_assessment_id=?",
                            new String[]{id}
                    );

                    break;

                case "business_owner":

                    deleted = db.delete(
                            "business_owner",
                            "business_owner_id=?",
                            new String[]{id}
                    );

                    break;

                case "qa_auditor":

                    deleted = db.delete(
                            "qa_auditor",
                            "qa_auditor_id=?",
                            new String[]{id}
                    );

                    break;

                case "it_owner":

                    deleted = db.delete(
                            "it_owner",
                            "it_owner_id=?",
                            new String[]{id}
                    );

                    break;

                default:

                    throw new Exception(
                            "Deletion is not supported " +
                                    "for this table."
                    );
            }

            if (deleted == 0) {

                throw new Exception(
                        "Record not found or already deleted."
                );
            }

            db.setTransactionSuccessful();

            Toast.makeText(
                    this,
                    "Record Deleted Successfully",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } catch (Exception e) {

            error(
                    "Delete Failed: " +
                            e.getMessage() +
                            "\n\nNo changes from this deletion " +
                            "were committed."
            );

        } finally {

            db.endTransaction();
        }
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    private void error(String message) {

        new AlertDialog.Builder(this)
                .setTitle("Database Message")
                .setMessage(message)
                .setPositiveButton(
                        "OK",
                        null
                )
                .show();
    }
}
