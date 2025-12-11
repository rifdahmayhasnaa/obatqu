package com.example.obatqu.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.obatqu.R;
import com.example.obatqu.activity.NotificationAlertActivity;

public class NotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "obat_reminder";
    private static final int NOTIFICATION_ID = 12345;

    @Override
    public void onReceive(Context context, Intent intent) {
        String namaObat = intent.getStringExtra("nama_obat");
        String jam = intent.getStringExtra("jam");
        int obatId = intent.getIntExtra("obat_id", 0);

        // Show standard notification
        showStandardNotification(context, namaObat, jam, obatId);

        // Show full screen alert
        showFullScreenAlert(context, namaObat, jam, obatId);
    }

    private void showStandardNotification(Context context, String namaObat, String jam, int obatId) {
        createNotificationChannel(context);

        Intent notificationIntent = new Intent(context, NotificationAlertActivity.class);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        notificationIntent.putExtra("nama_obat", namaObat);
        notificationIntent.putExtra("jam", jam);
        notificationIntent.putExtra("obat_id", obatId);

        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                context,
                obatId,
                notificationIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("⏰ SAATNYA MINUM OBAT!")
                .setContentText("Minum " + namaObat + " sekarang (" + jam + ")")
                .setContentIntent(pendingIntent)
                .setAutoCancel(false)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setSound(soundUri)
                .setVibrate(new long[]{0, 500, 250, 500})
                .setLights(0xFF2196F3, 3000, 3000);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (notificationManager.areNotificationsEnabled()) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        }
    }

    private void showFullScreenAlert(Context context, String namaObat, String jam, int obatId) {
        Intent fullScreenIntent = new Intent(context, NotificationAlertActivity.class);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        fullScreenIntent.putExtra("nama_obat", namaObat);
        fullScreenIntent.putExtra("jam", jam);
        fullScreenIntent.putExtra("obat_id", obatId);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(fullScreenIntent);
        } else {
            context.startActivity(fullScreenIntent);
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Obat",
                    android.app.NotificationManager.IMPORTANCE_MAX
            );
            channel.setDescription("Notifikasi pengingat jadwal minum obat");
            channel.enableVibration(true);
            channel.enableLights(true);
            channel.setLightColor(0xFF2196F3);
            channel.setShowBadge(true);

            android.app.NotificationManager notificationManager =
                    context.getSystemService(android.app.NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}