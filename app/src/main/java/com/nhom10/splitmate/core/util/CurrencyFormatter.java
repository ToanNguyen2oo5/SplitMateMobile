package com.nhom10.splitmate.core.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Định dạng tiền VNĐ theo chuẩn Việt Nam: 4.000.000đ. */
public final class CurrencyFormatter {
    private CurrencyFormatter() { }

    private static DecimalFormat numberFormat() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", symbols);
    }

    public static String formatNumber(long amount) {
        return numberFormat().format(amount);
    }

    public static String format(long amount) {
        return formatNumber(amount) + "đ";
    }

    /** Hiển thị số dư kèm dấu: +1.000đ hoặc -1.000đ. */
    public static String formatSigned(long amount) {
        if (amount > 0) return "+" + format(amount);
        if (amount < 0) return "-" + format(-amount);
        return format(0);
    }

    /** Lấy số tiền từ chuỗi người dùng nhập (bỏ dấu chấm phân cách). Trả về 0 nếu rỗng. */
    public static long parse(String text) {
        if (text == null) return 0;
        StringBuilder digits = new StringBuilder();
        for (char ch : text.toCharArray()) if (Character.isDigit(ch)) digits.append(ch);
        if (digits.length() == 0) return 0;
        try {
            return Long.parseLong(digits.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
