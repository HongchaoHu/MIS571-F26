package com.example.vendorauditgroup1;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.*;

public final class DatabaseManager {
    private static final String NAME = "vendor_audit.db";
    private static SQLiteDatabase database;
    public static synchronized SQLiteDatabase open(Context context) throws IOException {
        if (database != null && database.isOpen()) return database;
        File destination = context.getDatabasePath(NAME);
        File folder = destination.getParentFile();
        if (!folder.exists() && !folder.mkdirs()) throw new IOException("Cannot create database folder");
        if (!destination.exists()) {
            File temp = new File(folder, NAME + ".tmp");
            try (InputStream in = context.getAssets().open(NAME); OutputStream out = new FileOutputStream(temp)) {
                byte[] bytes = new byte[8192]; int n;
                while ((n = in.read(bytes)) != -1) out.write(bytes, 0, n);
            }
            if (!temp.renameTo(destination)) throw new IOException("Cannot install bundled database");
        }
        database = SQLiteDatabase.openDatabase(destination.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
        database.execSQL("PRAGMA foreign_keys=ON");
        return database;
    }
    public static String scalar(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) { return c.moveToFirst() ? c.getString(0) : "0"; }
    }
    private DatabaseManager() {}
}
