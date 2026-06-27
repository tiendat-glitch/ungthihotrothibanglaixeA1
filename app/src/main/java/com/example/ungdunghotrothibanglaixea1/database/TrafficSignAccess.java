package com.example.ungdunghotrothibanglaixea1.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.ungdunghotrothibanglaixea1.models.TrafficSign;

import java.util.ArrayList;
import java.util.List;

public class TrafficSignAccess {
    private final SQLiteOpenHelper openHelper;
    private SQLiteDatabase database;
    private static TrafficSignAccess instance;

    private TrafficSignAccess(Context context) {
        this.openHelper = new DatabaseHelper(context);
    }

    public static TrafficSignAccess getInstance(Context context) {
        if (instance == null) {
            instance = new TrafficSignAccess(context);
        }
        return instance;
    }

    public void open() { this.database = openHelper.getWritableDatabase(); }
    public void close() { if (database != null) this.database.close(); }

    /**
     * Lấy danh sách biển báo từ bảng tbl_traffic_signs theo thể loại (type)
     */
    public List<TrafficSign> getTrafficSignsByType(String type) {
        List<TrafficSign> list = new ArrayList<>();
        if (database == null || !database.isOpen()) return list;

        try {
            Cursor cursor = database.rawQuery("SELECT * FROM tbl_traffic_signs WHERE type = ?", new String[]{type});
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                    String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    String imgName = cursor.getString(cursor.getColumnIndexOrThrow("image_name"));
                    String signType = cursor.getString(cursor.getColumnIndexOrThrow("type"));

                    list.add(new TrafficSign(id, title, desc, imgName, signType));
                } while (cursor.moveToNext());
            }
            if (cursor != null) cursor.close();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi lấy danh sách biển báo theo loại: " + type, e);
        }
        return list;
    }
}
