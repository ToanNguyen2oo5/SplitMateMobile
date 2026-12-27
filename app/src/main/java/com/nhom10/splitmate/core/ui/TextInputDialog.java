package com.nhom10.splitmate.core.ui;

import android.content.Context;
import android.view.LayoutInflater;

import androidx.annotation.StringRes;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.databinding.DialogTextInputBinding;

import java.util.function.Consumer;

/** Hộp thoại nhập một dòng văn bản (thêm / đổi tên thành viên). */
public final class TextInputDialog {
    private TextInputDialog() { }

    public static void show(Context context, @StringRes int title, @StringRes int hint, String initial,
                            Consumer<String> onSave) {
        DialogTextInputBinding binding = DialogTextInputBinding.inflate(LayoutInflater.from(context));
        binding.layoutInput.setHint(hint);
        binding.editInput.setText(initial);
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String text = UiUtils.textOf(binding.editInput);
                    if (!text.isEmpty()) onSave.accept(text);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
