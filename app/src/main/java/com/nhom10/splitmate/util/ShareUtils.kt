package com.nhom10.splitmate.util

import android.content.Context
import android.content.Intent

/** Mở Android Sharesheet để gửi văn bản qua Zalo, Messenger... */
object ShareUtils {
    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
