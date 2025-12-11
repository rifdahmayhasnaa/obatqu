package com.example.obatqu.service;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

import com.example.obatqu.R;
import com.example.obatqu.activity.MainActivity;
import com.example.obatqu.model.notifikasi;
import com.example.obatqu.receiver.AlarmReceiver;

import java.util.Calendar;

public class NotificationService extends Service {
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable checkNotificationRunnable;

    // NOTIFICATION CONSTANTS
    private static final int NOTIFICATION_ID = 9999;
    private static final String CHANNEL_ID = "ObatQuServiceChannel";
    private static final String CHANNEL_NAME = "Layanan Pengingat Obat";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, createNotification());
        startNotificationCheck();
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Memantau dan mengelola pengingat obat Anda");
            channel.setShowBadge(false);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("ObatQu Aktif")
                .setContentText("Memantau jadwal pengingat obat Anda")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setAutoCancel(false)
                .build();
    }

    private void startNotificationCheck() {
        checkNotificationRunnable = new Runnable() {
            @Override
            public void run() {
                checkAndTriggerNotifications();
                handler.postDelayed(checkNotificationRunnable, 60000);
            }
        };
        handler.post(checkNotificationRunnable);
    }

    private void checkAndTriggerNotifications() {
        try {
            Calendar now = Calendar.getInstance();
            int currentHour = now.get(Calendar.HOUR_OF_DAY);
            int currentMinute = now.get(Calendar.MINUTE);
            String currentTime = String.format("%02d:%02d", currentHour, currentMinute);

            // You can match it with active notifikasi if you want.
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setAlarm(Context context, notifikasi notifikasi) {
        if (!notifikasi.isStatusAktif()) return;

        try {
            String[] timeParts = notifikasi.getJamNotifikasi().split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(context, AlarmReceiver.class);
            intent.putExtra("obat_id", notifikasi.getId());
            intent.putExtra("nama_obat", notifikasi.getNamaObat());
            intent.putExtra("jam", notifikasi.getJamNotifikasi());
            intent.setAction("com.example.obatqu.ALARM_" + notifikasi.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifikasi.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setRepeating(
                                AlarmManager.RTC_WAKEUP,
                                calendar.getTimeInMillis(),
                                AlarmManager.INTERVAL_DAY,
                                pendingIntent
                        );
                    }
                } else {
                    alarmManager.setRepeating(
                            AlarmManager.RTC_WAKEUP,
                            calendar.getTimeInMillis(),
                            AlarmManager.INTERVAL_DAY,
                            pendingIntent
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void cancelAlarm(Context context, notifikasi notifikasi) {
        try {
            Intent intent = new Intent(context, AlarmReceiver.class);
            intent.setAction("com.example.obatqu.ALARM_" + notifikasi.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifikasi.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (checkNotificationRunnable != null) {
            handler.removeCallbacks(checkNotificationRunnable);
        }
    }
}