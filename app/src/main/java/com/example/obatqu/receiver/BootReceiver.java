package com.example.obatqu.receiver;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.notifikasi;

import java.util.Calendar;
import java.util.List;

/**
 * BootReceiver: Reschedule semua alarm aktif setelah HP restart
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) {
            return;
        }

        if (intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED) ||
                intent.getAction().equals("android.intent.action.QUICKBOOT_POWERON")) {

            Log.d(TAG, "🔄 BOOT COMPLETED - Rescheduling all active alarms...");

            try {
                DatabaseHelper dbHelper = new DatabaseHelper(context);
                List<notifikasi> activeNotifs = dbHelper.getActiveNotifikasi();

                Log.d(TAG, "📋 Found " + activeNotifs.size() + " active notifications to reschedule");

                for (notifikasi notif : activeNotifs) {
                    rescheduleAlarm(context, notif);
                }

                Log.d(TAG, "✅ All alarms rescheduled successfully after boot");

            } catch (Exception e) {
                Log.e(TAG, "❌ Error rescheduling alarms after boot", e);
            }
        }
    }

    /**
     * Reschedule alarm untuk notifikasi tertentu
     */
    private void rescheduleAlarm(Context context, notifikasi n) {
        try {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager == null) {
                Log.e(TAG, "❌ AlarmManager is null");
                return;
            }

            // Parse jam
            String[] timeParts = n.getJamNotifikasi().split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            // Set waktu alarm
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            // Jika waktu sudah lewat hari ini, jadwalkan untuk besok
            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            // Buat intent
            Intent intent = new Intent(context, AlarmReceiver.class);
            intent.putExtra("obat_id", n.getId());
            intent.putExtra("nama_obat", n.getNamaObat());
            intent.putExtra("jam", n.getJamNotifikasi());
            intent.putExtra("is_repeating", true);
            intent.setAction("com.example.obatqu.ALARM_" + n.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    n.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Set EXACT alarm
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            }

            Log.d(TAG, "✅ Rescheduled: " + n.getNamaObat() + " at " + n.getJamNotifikasi());

        } catch (Exception e) {
            Log.e(TAG, "❌ Error rescheduling alarm for: " + n.getNamaObat(), e);
        }
    }
}