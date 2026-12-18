package com.nhom10.splitmate.core.util;

import android.content.Context;
import android.content.Intent;

/** Mở Android Sharesheet để gửi văn bản qua Zalo, Messenger... */
public final class ShareUtils {
    private ShareUtils() { }

    public static void shareText(Context context, String title, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, title);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(intent, title));
    }
}
