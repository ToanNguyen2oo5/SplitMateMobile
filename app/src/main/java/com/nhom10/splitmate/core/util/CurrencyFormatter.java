package com.nhom10.splitmate.core.util;

import java.util.Locale;

/** Định dạng tiền VNĐ theo chuẩn Việt Nam: 4.000.000đ. */
public final class CurrencyFormatter {
    private CurrencyFormatter() { }

    public static String formatNumber(long amount) {
        return String.format(Locale.US, "%,d", amount).replace(',', '.');
    }

    public static String format(long amount) {
        return formatNumber(amount) + "đ";
    }

    /** Hiển thị số dư kèm dấu: +1.000đ hoặc -1.000đ. */
    public static String formatSigned(long amount) {
        return amount > 0 ? "+" + format(amount) : format(amount);
    }

    /** Lấy số tiền từ chuỗi người dùng nhập (chỉ giữ chữ số). Trả về 0 nếu rỗng hoặc quá lớn. */
    public static long parse(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
