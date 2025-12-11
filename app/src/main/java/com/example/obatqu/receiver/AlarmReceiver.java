package com.example.obatqu.receiver;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.example.obatqu.R;
import com.example.obatqu.activity.NotificationAlertActivity;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "AlarmReceiver";
    private static final String CHANNEL_ID = "obat_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String namaObat = intent.getStringExtra("nama_obat");
        String jam = intent.getStringExtra("jam");
        int id = intent.getIntExtra("obat_id", 0);

        Log.d(TAG, "🔔 ALARM TRIGGERED!");
        Log.d(TAG, "   Obat: " + namaObat);
        Log.d(TAG, "   Jam: " + jam);
        Log.d(TAG, "   ID: " + id);

        createNotificationChannel(context);
        launchFullScreenActivity(context, namaObat, jam, id);
        showFullScreenNotification(context, namaObat, jam, id);
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Obat",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi pengingat minum obat");
            channel.enableVibration(true);
            channel.enableLights(true);
            channel.setBypassDnd(true);
            channel.setShowBadge(true);

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void launchFullScreenActivity(Context context, String namaObat, String jam, int id) {
        try {
            Intent fullScreenIntent = new Intent(context, NotificationAlertActivity.class);
            fullScreenIntent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_NO_USER_ACTION |
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            );
            fullScreenIntent.putExtra("nama_obat", namaObat);
            fullScreenIntent.putExtra("jam", jam);
            fullScreenIntent.putExtra("obat_id", id);

            context.startActivity(fullScreenIntent);
            Log.d(TAG, "✅ Full screen activity launched");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error launching full screen", e);
        }
    }

    private void showFullScreenNotification(Context context, String namaObat, String jam, int id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "⚠️ POST_NOTIFICATIONS permission not granted");
                return;
            }
        }

        Intent fullScreenIntent = new Intent(context, NotificationAlertActivity.class);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        fullScreenIntent.putExtra("nama_obat", namaObat);
        fullScreenIntent.putExtra("jam", jam);
        fullScreenIntent.putExtra("obat_id", id);

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                id,
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("⏰ WAKTUNYA MINUM OBAT!")
                .setContentText(namaObat + " • " + jam)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(false)
                .setOngoing(true)
                .setVibrate(new long[]{0, 500, 250, 500})
                .setSound(android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(1000 + id, builder.build());
            Log.d(TAG, "✅ Notification shown with ID: " + (1000 + id));
        }
    }
}