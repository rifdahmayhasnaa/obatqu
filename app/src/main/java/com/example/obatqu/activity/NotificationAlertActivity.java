package com.example.obatqu.activity;

import android.app.NotificationManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.obatqu.R;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.RiwayatKonsumsi;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationAlertActivity extends AppCompatActivity {
    private static final String TAG = "NotificationAlert";
    private TextView tvNamaObat, tvJam;
    private Button btnAbaikan, btnTunda;
    private DatabaseHelper dbHelper;
    private String namaObat, jam;
    private int obatId;
    private android.media.MediaPlayer mediaPlayer;
    private SoundPool soundPool;
    private Handler snoozeHandler = new Handler(Looper.getMainLooper());
    private Runnable snoozeRunnable;
    private boolean isSnoozing = false;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_alert);

        // Set fullscreen flags
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        );

        // Get system services
        dbHelper = new DatabaseHelper(this);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        // Get data dari intent
        namaObat = getIntent().getStringExtra("nama_obat");
        jam = getIntent().getStringExtra("jam");
        obatId = getIntent().getIntExtra("obat_id", 0);

        initializeViews();
        setupAudioFocus();
        playAlarmSound();
        triggerVibration();
        turnOnScreen();

        // Implementasi modern untuk menonaktifkan tombol Kembali (mengganti onBackPressed())
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Menonaktifkan tombol/gesture kembali. User harus klik Abaikan atau Tunda
                Toast.makeText(NotificationAlertActivity.this, "Pilih Tunda atau Abaikan!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeViews() {
        tvNamaObat = findViewById(R.id.tv_nama_obat);
        tvJam = findViewById(R.id.tv_jam);
        btnAbaikan = findViewById(R.id.btn_abaikan);
        btnTunda = findViewById(R.id.btn_tunda);

        if (namaObat != null) {
            tvNamaObat.setText(namaObat);
        }
        if (jam != null) {
            tvJam.setText("Jam: " + jam);
        }

        btnAbaikan.setOnClickListener(v -> handleAbaikan());
        btnTunda.setOnClickListener(v -> handleTunda());
    }

    private void setupAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();

            soundPool = new SoundPool.Builder()
                    .setMaxStreams(2)
                    .setAudioAttributes(audioAttributes)
                    .build();
        }
    }

    private void playAlarmSound() {
        try {
            // Get default alarm ringtone
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

            // Create MediaPlayer
            mediaPlayer = new android.media.MediaPlayer();
            mediaPlayer.setDataSource(this, alarmUri);
            mediaPlayer.setLooping(true);

            // Set volume ke maksimal
            mediaPlayer.setVolume(1.0f, 1.0f);

            // Prepare dan start
            mediaPlayer.prepare();
            mediaPlayer.start();

            Log.d(TAG, "Sound started for: " + namaObat + " at " + jam);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error playing sound: " + e.getMessage());
        }
    }

    private void stopAlarmSound() {
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }

            if (soundPool != null) {
                soundPool.release();
                soundPool = null;
            }

            Log.d(TAG, "Sound stopped");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void triggerVibration() {
        try {
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Pola getaran untuk durasi panjang
                    long[] pattern = {0, 1000, 1000}; // Tunggu 0ms, Getar 1000ms, Tunggu 1000ms
                    VibrationEffect effect = VibrationEffect.createWaveform(
                            pattern,
                            0 // Ulangi dari indeks 0
                    );
                    vibrator.vibrate(effect);
                } else {
                    // Untuk API < O, ulangi getaran secara manual atau gunakan fungsi vibrate lama
                    vibrator.vibrate(new long[]{0, 1000}, 0); // Pola getaran yang sama, ulangi
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Metode baru untuk menghentikan getaran
    private void stopVibration() {
        if (vibrator != null) {
            vibrator.cancel();
            Log.d(TAG, "Vibration cancelled");
        }
    }

    private void turnOnScreen() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setShowWhenLocked(true);
                setTurnScreenOn(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void handleAbaikan() {
        stopAlarmSound();
        stopVibration(); // Hentikan getaran
        isSnoozing = false;

        // Dismiss notification
        NotificationManager notificationManager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(1000 + obatId); // Gunakan ID yang sama dengan AlarmReceiver
        }

        // Simpan ke riwayat konsumsi
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

            String tanggal = dateFormat.format(new Date());
            String waktuKonsumsi = timeFormat.format(new Date()); // Waktu sebenarnya dikonsumsi

            RiwayatKonsumsi riwayat = new RiwayatKonsumsi(
                    namaObat,
                    waktuKonsumsi, // Bukan jam jadwal, tapi jam actual konsumsi
                    "Sesuai jadwal (Dijadwalkan: " + jam + ")", // Info jadwal di dosis
                    0,
                    tanggal
            );

            long result = dbHelper.addRiwayat(riwayat);
            if (result != -1) {
                Toast.makeText(this, "✓ Konsumsi " + namaObat + " dicatat", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "✅ Riwayat saved: " + namaObat + " at " + waktuKonsumsi);
            } else {
                Log.e(TAG, "❌ Failed to save riwayat");
                Toast.makeText(this, "❌ Gagal menyimpan riwayat", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "❌ Error saving riwayat: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        // Remove snooze callback jika ada
        if (snoozeRunnable != null) {
            snoozeHandler.removeCallbacks(snoozeRunnable);
        }

        finish();
    }

    private void handleTunda() {
        if (!isSnoozing) {
            isSnoozing = true;
            stopAlarmSound();
            stopVibration(); // Hentikan getaran

            Toast.makeText(this, "⏱️ Notifikasi ditunda 5 menit", Toast.LENGTH_SHORT).show();

            // Snooze selama 5 menit
            snoozeRunnable = () -> {
                if (!isSnoozing) return; // Jika sudah abaikan, stop

                playAlarmSound();
                triggerVibration(); // Mulai getaran lagi
                isSnoozing = false;

                Log.d(TAG, "Snooze ended, sound restarted");
            };

            snoozeHandler.postDelayed(snoozeRunnable, 5 * 60 * 1000); // 5 minutes
            Log.d(TAG, "Snooze activated for 5 minutes");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAlarmSound();
        stopVibration(); // Pastikan getaran berhenti
        if (snoozeRunnable != null) {
            snoozeHandler.removeCallbacks(snoozeRunnable);
        }
    }
}