package com.nhom10.splitmate.core.ui;

import android.content.Context;
import android.view.LayoutInflater;

import androidx.annotation.StringRes;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.databinding.DialogTextInputBinding;

/** Hộp thoại nhập một dòng văn bản (thêm / đổi tên thành viên). */
public final class TextInputDialog {
    public interface OnText {
        void onText(String text);
    }

    private TextInputDialog() { }

    public static void show(Context context, @StringRes int title, @StringRes int hint, String initial, OnText onText) {
        DialogTextInputBinding binding = DialogTextInputBinding.inflate(LayoutInflater.from(context));
        binding.layoutInput.setHint(hint);
        binding.editInput.setText(initial);
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String text = binding.editInput.getText() == null ? "" : binding.editInput.getText().toString().trim();
                    if (!text.isEmpty()) onText.onText(text);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
