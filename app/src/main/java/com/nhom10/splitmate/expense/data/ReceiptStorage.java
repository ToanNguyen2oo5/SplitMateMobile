package com.nhom10.splitmate.expense.data;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.UUID;

/** Sao chép ảnh hóa đơn người dùng chọn vào bộ nhớ riêng của ứng dụng. */
public class ReceiptStorage {
    private final Context context;

    public ReceiptStorage(Context context) {
        this.context = context;
    }

    /** Trả về đường dẫn file đã lưu, hoặc null nếu thất bại. */
    public String saveReceipt(Uri source) {
        File folder = new File(context.getFilesDir(), "receipts");
        folder.mkdirs();
        File target = new File(folder, "receipt_" + UUID.randomUUID() + ".jpg");
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            Files.copy(in, target.toPath());
            return target.getAbsolutePath();
        } catch (Exception e) {
            target.delete();
            return null;
        }
    }

    public void deleteReceipt(String path) {
        if (path != null) new File(path).delete();
    }
}
