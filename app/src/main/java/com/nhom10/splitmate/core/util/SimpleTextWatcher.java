package com.nhom10.splitmate.core.util;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Consumer;

/** TextWatcher rút gọn: chỉ báo nội dung sau khi người dùng gõ. */
public class SimpleTextWatcher implements TextWatcher {
    private final Consumer<String> onTextChanged;

    public SimpleTextWatcher(Consumer<String> onTextChanged) {
        this.onTextChanged = onTextChanged;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    @Override public void afterTextChanged(Editable s) { onTextChanged.accept(s.toString()); }
}
