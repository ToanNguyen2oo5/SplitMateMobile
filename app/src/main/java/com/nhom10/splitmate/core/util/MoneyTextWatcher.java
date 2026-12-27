package com.nhom10.splitmate.core.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.util.function.LongConsumer;

/** Tự động thêm dấu chấm phân cách hàng nghìn khi người dùng nhập số tiền. */
public class MoneyTextWatcher implements TextWatcher {
    private final EditText editText;
    private final LongConsumer onAmountChanged;
    private boolean formatting;

    public MoneyTextWatcher(EditText editText, LongConsumer onAmountChanged) {
        this.editText = editText;
        this.onAmountChanged = onAmountChanged;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(Editable s) {
        if (formatting) return; // setText() bên dưới gọi lại hàm này, bỏ qua để không lặp vô hạn

        String typed = s.toString();
        long amount = CurrencyFormatter.parse(typed);
        String formatted = typed.isEmpty() ? "" : CurrencyFormatter.formatNumber(amount);
        if (!formatted.equals(typed)) {
            formatting = true;
            editText.setText(formatted);
            editText.setSelection(formatted.length());
            formatting = false;
        }
        onAmountChanged.accept(amount);
    }
}
