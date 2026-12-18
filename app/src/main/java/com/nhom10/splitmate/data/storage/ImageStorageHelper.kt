package com.nhom10.splitmate.data.storage

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

/** Sao chép ảnh hóa đơn người dùng chọn vào bộ nhớ riêng của ứng dụng. */
class ImageStorageHelper(private val context: Context) {

    private val receiptDir: File
        get() = File(context.filesDir, "receipts").apply { mkdirs() }

    /** Trả về đường dẫn tuyệt đối của file đã lưu, hoặc null nếu thất bại. */
    fun saveReceipt(source: Uri): String? = runCatching {
        val target = File(receiptDir, "receipt_${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(source)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        target.absolutePath
    }.getOrNull()

    fun deleteReceipt(path: String?) {
        if (path.isNullOrBlank()) return
        val file = File(path)
        if (file.parentFile == receiptDir) file.delete()
    }
}
