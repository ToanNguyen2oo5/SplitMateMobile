package com.nhom10.splitmate.core.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

/** Tự động thêm dấu chấm phân cách hàng nghìn khi người dùng nhập số tiền. */
public class MoneyTextWatcher implements TextWatcher {

    public interface OnAmountChanged {
        void onAmountChanged(long amount);
    }

    private final EditText editText;
    private final OnAmountChanged listener;
    private boolean selfChange;

    public MoneyTextWatcher(EditText editText, OnAmountChanged listener) {
        this.editText = editText;
        this.listener = listener;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(Editable s) {
        if (selfChange) return;
        long amount = CurrencyFormatter.parse(s.toString());
        String formatted = amount == 0 && s.length() == 0 ? "" : CurrencyFormatter.formatNumber(amount);
        if (!formatted.equals(s.toString())) {
            selfChange = true;
            editText.setText(formatted);
            editText.setSelection(formatted.length());
            selfChange = false;
        }
        if (listener != null) listener.onAmountChanged(amount);
    }
}
