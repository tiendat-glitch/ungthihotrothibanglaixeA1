package com.example.ungdunghotrothibanglaixea1.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "gplx_database.db";
    private static final int DATABASE_VERSION = 1;
    private final Context context;
    private final String databasePath;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
        this.databasePath = context.getDatabasePath(DATABASE_NAME).getAbsolutePath();
    }

    public void checkAndCopyDatabase() {
        File dbFile = new File(databasePath);
        if (!dbFile.exists()) {
            // Create directories if they don't exist
            dbFile.getParentFile().mkdirs();
            try {
                copyDatabaseFromAssets();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void copyDatabaseFromAssets() throws IOException {
        InputStream input = context.getAssets().open(DATABASE_NAME);
        OutputStream output = new FileOutputStream(databasePath);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = input.read(buffer)) > 0) {
            output.write(buffer, 0, length);
        }
        output.flush();
        output.close();
        input.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
}
