package com.nhom10.splitmate.settlement.notify;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.nhom10.splitmate.R;

import java.util.List;

/** Gửi thông báo trên thiết bị, nhắc các khoản nợ cần thanh toán (FR-22). */
public final class DebtReminderNotifier {
    private static final String CHANNEL_ID = "debt_reminder";

    private DebtReminderNotifier() { }

    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.notification_channel_reminder), NotificationManager.IMPORTANCE_DEFAULT);
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** Trước Android 13 không cần xin quyền thông báo. */
    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true;
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Chỉ gọi khi canNotify() trả về true. */
    @SuppressLint("MissingPermission")
    public static void notifyDebts(Context context, long groupId, String groupTitle, List<String> lines) {
        NotificationCompat.InboxStyle style = new NotificationCompat.InboxStyle();
        for (String line : lines) style.addLine(line);
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_receipt)
                .setContentTitle(context.getString(R.string.reminder_title, groupTitle))
                .setContentText(lines.get(0))
                .setStyle(style)
                .setAutoCancel(true)
                .build();
        NotificationManagerCompat.from(context).notify((int) groupId, notification);
    }
}
