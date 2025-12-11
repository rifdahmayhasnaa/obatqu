package com.example.obatqu.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;

public class NotificationDialog {
    private static Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable snoozeRunnable;

    public static void showMedicineNotification(Context context, String medicineName, String time) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Pengingat Minum Obat");
        builder.setMessage("Saatnya minum " + medicineName + "\nJam: " + time);
        builder.setCancelable(false);

        builder.setPositiveButton("Abaikan", (dialog, which) -> {
            dialog.dismiss();
            if (snoozeRunnable != null) {
                handler.removeCallbacks(snoozeRunnable);
            }
        });

        builder.setNegativeButton("Tunda 5 Menit", (dialog, which) -> {
            dialog.dismiss();

            // Tunda notifikasi selama 5 menit
            snoozeRunnable = () -> {
                showMedicineNotification(context, medicineName, time);
            };
            handler.postDelayed(snoozeRunnable, 5 * 60 * 1000);
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}