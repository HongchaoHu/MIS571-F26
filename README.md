# MIS 571 Group 1 - Vendor Audit Tracking

Android application and SQLite database for the MIS 571 Vendor Audit and Qualification Tracking System.

## Final application

Open `Src/VendorAuditApplicationGroup1/` in Android Studio. This Java application contains the completed dashboard, vendor search, maintenance forms, and audit reports.

The Kotlin project in `android/` is an unused starter project. It contains only a placeholder `records` table and is not the final application.

## Bundled database

The app uses `Src/VendorAuditApplicationGroup1/app/src/main/assets/vendor_audit.db`.

On first launch, Android copies the bundled database into the application's private database directory. Reinstalling or clearing app data restores the original data. The database contains:

- 100 vendors
- 100 audits
- 100 QA audits
- 100 IT audits
- 100 cybersecurity assessments
- Business-owner, QA-auditor, and IT-owner reference tables

A086 intentionally demonstrates a record-quality anomaly: its completion date is earlier than its start date.

## Run instructions

1. Install Android Studio and Android SDK Platform 35.
2. Open `Src/VendorAuditApplicationGroup1/`.
3. Set `sdk.dir` in `local.properties` for the current Windows or macOS environment.
4. Sync Gradle and create or select an Android emulator.
5. Run the `app` configuration.

Do not commit `local.properties`, private databases, generated build output, `.gradle/`, or `.idea/`. The bundled mock database is required for the app.

## Repository contents

- `Src/FinalProject.sql` - schema and indexes; run against an empty SQLite database.
- `Src/audit_queries_script.sql` - 16 standalone SQLite query examples. These are not all available as app reports.
- `Src/VendorAuditApplicationGroup1/` - final Android application.
- `Src/MIS 571 Project Report Group 1.docx` - final project report.
- `Src/semester_project_presentation.pptx` - final presentation.
- `Src/Final Project Code Listing.zip` - application source, schema, query script, and bundled sample database.
- `Src/milestone_3.docx` - Milestone 3 deliverable.
- `*.url` files - SharePoint shortcuts to original course materials.
