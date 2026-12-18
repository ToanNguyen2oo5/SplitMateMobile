package com.nhom10.splitmate.core.database;

import android.database.Cursor;

/** Hàm tiện ích đọc dữ liệu từ Cursor theo tên cột. */
public final class CursorUtils {
    private CursorUtils() { }

    public static long getLong(Cursor c, String column) {
        return c.getLong(c.getColumnIndexOrThrow(column));
    }

    public static double getDouble(Cursor c, String column) {
        return c.getDouble(c.getColumnIndexOrThrow(column));
    }

    public static String getString(Cursor c, String column) {
        int idx = c.getColumnIndexOrThrow(column);
        return c.isNull(idx) ? null : c.getString(idx);
    }

    public static String[] args(Object... values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) result[i] = String.valueOf(values[i]);
        return result;
    }
}
