package com.nhom10.splitmate.expense.data;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/** Sao chép ảnh hóa đơn người dùng chọn vào bộ nhớ riêng của ứng dụng. */
public class ReceiptStorage {
    private final Context context;

    public ReceiptStorage(Context context) {
        this.context = context.getApplicationContext();
    }

    private File receiptDir() {
        File dir = new File(context.getFilesDir(), "receipts");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    /** Trả về đường dẫn file đã lưu, hoặc null nếu thất bại. */
    public String saveReceipt(Uri source) {
        File target = new File(receiptDir(), "receipt_" + UUID.randomUUID() + ".jpg");
        try (InputStream in = context.getContentResolver().openInputStream(source);
             OutputStream out = new FileOutputStream(target)) {
            if (in == null) return null;
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return target.getAbsolutePath();
        } catch (Exception e) {
            target.delete();
            return null;
        }
    }

    public void deleteReceipt(String path) {
        if (path == null || path.isEmpty()) return;
        File file = new File(path);
        if (receiptDir().equals(file.getParentFile())) file.delete();
    }
}
