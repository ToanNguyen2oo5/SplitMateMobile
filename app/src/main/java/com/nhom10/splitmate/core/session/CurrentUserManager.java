package com.nhom10.splitmate.core.session;

import android.content.Context;
import android.content.SharedPreferences;

/** Lưu id của người dùng hiện tại (chủ thiết bị) trong SharedPreferences. */
public class CurrentUserManager {
    private static final String PREFS = "splitmate_prefs";
    private static final String KEY_CURRENT_USER = "current_user_id";

    private final SharedPreferences prefs;

    public CurrentUserManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Trả về -1 nếu chưa khởi tạo. */
    public long getCurrentUserId() {
        return prefs.getLong(KEY_CURRENT_USER, -1L);
    }

    public void setCurrentUserId(long userId) {
        prefs.edit().putLong(KEY_CURRENT_USER, userId).apply();
    }
}
