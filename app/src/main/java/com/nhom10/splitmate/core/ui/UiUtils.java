package com.nhom10.splitmate.core.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.CurrencyFormatter;

import java.util.Locale;

/** Các hàm giao diện dùng chung: ảnh đại diện chữ cái, số dư xanh/đỏ, hộp thoại xác nhận. */
public final class UiUtils {
    private static final int[] AVATAR_COLORS = {
            R.color.chart_1, R.color.chart_2, R.color.chart_3, R.color.chart_4,
            R.color.chart_5, R.color.chart_6, R.color.chart_7,
    };

    private UiUtils() { }

    /** Nội dung ô nhập, đã bỏ khoảng trắng ở hai đầu. */
    public static String textOf(EditText edit) {
        return edit.getText().toString().trim();
    }

    public static int colorForIndex(Context context, long index) {
        int position = (int) (index % AVATAR_COLORS.length);
        return ContextCompat.getColor(context, AVATAR_COLORS[position]);
    }

    /** Hiển thị chữ cái đầu của tên. TextView phải dùng nền @drawable/bg_avatar. */
    public static void bindAvatar(TextView view, String name, long id) {
        view.setText(name.substring(0, 1).toUpperCase(Locale.ROOT));
        view.setBackgroundTintList(ColorStateList.valueOf(colorForIndex(view.getContext(), id)));
    }

    /** Tên thành viên, thêm chữ "(bạn)" nếu là người đang dùng ứng dụng. */
    public static String nameWithYou(Context context, String name, boolean isMe) {
        return isMe ? context.getString(R.string.label_you_suffix, name) : name;
    }

    /** Xanh = được nhận, đỏ = phải trả, xám = đã xong. */
    public static void bindBalance(TextView view, long balance) {
        int color = R.color.text_secondary;
        if (balance > 0) color = R.color.positive_green;
        if (balance < 0) color = R.color.negative_red;
        view.setText(CurrencyFormatter.formatSigned(balance));
        view.setTextColor(ContextCompat.getColor(view.getContext(), color));
    }

    /** Hỏi lại trước khi làm một việc quan trọng (xóa, đánh dấu đã trả...). */
    public static void confirm(Context context, @StringRes int title, String message,
                               @StringRes int action, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(action, (dialog, which) -> onConfirm.run())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
