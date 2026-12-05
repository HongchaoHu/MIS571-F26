VENDOR AUDIT APPLICATION GROUP 1 — ANDROID STUDIO SETUP

1. Install Android Studio (recent version with Android Gradle Plugin 8.7 support) and Android SDK Platform 35.
2. Unzip this project folder.
3. In Android Studio choose File > Open and select the VendorAuditApplicationGroup1 folder (the one containing settings.gradle).
4. Wait for Gradle Sync; install requested SDK components if prompted. Gradle may need internet for Android Gradle Plugin.
5. Open Device Manager > Create Device > Pixel phone > choose an installed Android system image > Finish.
6. Press Run (green triangle). Select the emulator.
7. The app launches as "Vendor Audit Application Group 1".

The bundled SQLite file is app/src/main/assets/vendor_audit.db.
On FIRST launch it is copied to the app's private databases folder. It is NOT overwritten on later launches, preserving edits.
To start again with the original data, uninstall the app or clear app storage and relaunch.

Java: app/src/main/java/com/example/vendorauditgroup1/
  MainActivity.java — dashboard, vendor search, audit details, 16 reports, table navigation
  DatabaseManager.java — installs/opens SQLite file and enables foreign keys
  QueryCatalog.java — 16 SQL SELECT queries
  EditActivity.java — generic Add/Edit form for each of the 8 tables
XML: app/src/main/res/layout/activity_main.xml and activity_edit.xml
      app/src/main/res/values/strings.xml, styles.xml, colors.xml
Manifest: app/src/main/AndroidManifest.xml

DATA ENTRY:
- Add vendors using Vendors > Add Vendor.
- Maintain > select a table > Add New Record / Edit existing record.
- For audit records, vendor_id and business_owner_id must exist.
- For QA and IT audits, audit_id must exist. For cyber assessment, it_audit_id must exist.
- Primary keys for integer-ID tables can be left blank when adding (auto-numbered).
- For audit IDs and vendor IDs, enter e.g. A101 and V101.
- For dates, enter YYYY-MM-DD.
- No qualification table is used; audit_category is the column name.

DEMO CHECKLIST:
Dashboard shows 100 vendors and 100 audits; search V001; open audit A001; run Reports > Cyber Remediation Required; Maintain > vendor > edit contact; return and search to verify update.

NOTES:
- This is a local/offline student demo, not a production GxP validated system.
- No authentication, electronic signatures, audit trail, or encryption are implemented.
- The mockup contains an intentional data-quality anomaly in A086.
- Report 'Physical Audit Schedule' lists all physical audits, including past dates, to avoid misleading 'upcoming' claims.
- The app displays up to 200 results per query.
- After editing, return to the relevant screen or rerun search/report to refresh displayed results.
- If you edit the bundled .db AFTER installing, uninstall/clear app data to load the new bundled file.
- The final Android build passed successfully on December 5, 2026.
- Set sdk.dir in local.properties for the current development computer; do not commit this machine-specific file.
