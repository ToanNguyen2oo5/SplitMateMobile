package com.nhom10.splitmate.core.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Định dạng ngày tháng theo chuẩn dd/MM/yyyy. */
public final class DateUtils {
    public static final String DATE_PATTERN = "dd/MM/yyyy";

    private DateUtils() { }

    public static String formatDate(long timestamp) {
        return new SimpleDateFormat(DATE_PATTERN, Locale.forLanguageTag("vi-VN")).format(new Date(timestamp));
    }

    /** Khóa tháng dạng yyyyMM để nhóm/sắp xếp. */
    public static int monthKey(long timestamp) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(timestamp);
        return c.get(Calendar.YEAR) * 100 + c.get(Calendar.MONTH) + 1;
    }

    public static String monthKeyLabel(int key) {
        return String.format(Locale.US, "%02d/%d", key % 100, key / 100);
    }
}
