package com.nhom10.splitmate.core.ui;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.CurrencyFormatter;

/** Các hàm hiển thị dùng chung: ảnh đại diện chữ cái, số dư xanh/đỏ. */
public final class UiUtils {
    private static final int[] AVATAR_COLORS = {
            R.color.chart_1, R.color.chart_2, R.color.chart_3, R.color.chart_4,
            R.color.chart_5, R.color.chart_6, R.color.chart_7,
    };

    private UiUtils() { }

    public static int colorForIndex(android.content.Context context, long index) {
        int i = (int) (Math.abs(index) % AVATAR_COLORS.length);
        return ContextCompat.getColor(context, AVATAR_COLORS[i]);
    }

    /** TextView phải dùng nền @drawable/bg_avatar. */
    public static void bindAvatar(TextView view, String name, long id) {
        String trimmed = name == null ? "" : name.trim();
        view.setText(trimmed.isEmpty() ? "?" : trimmed.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        view.setBackgroundTintList(ColorStateList.valueOf(colorForIndex(view.getContext(), id)));
    }

    /** Xanh = được nhận, đỏ = phải trả. */
    public static void bindBalance(TextView view, long balance) {
        view.setText(CurrencyFormatter.formatSigned(balance));
        int color = balance > 0 ? R.color.positive_green
                : balance < 0 ? R.color.negative_red : R.color.text_secondary;
        view.setTextColor(ContextCompat.getColor(view.getContext(), color));
    }
}
