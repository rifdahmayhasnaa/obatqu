package com.example.obatqu.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.obatqu.R;
import com.example.obatqu.adapter.NotifikasiAdapter;
import com.example.obatqu.adapter.ObatAdapter;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.user;
import com.example.obatqu.service.NotificationService;
import com.example.obatqu.utils.ThemeHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 100;

    private TextView tvSapaan;
    private RecyclerView rvObatAktif, rvNotifikasiTerdekat;
    private Button btnTambahObat, btnAturNotifikasi, btnTestAlarm, btnLihatSemuaPanduan;
    private ImageView btnSettings;
    private LinearLayout cardPanduanDemam, cardPanduanBatuk, cardPanduanFlu, cardPanduanSakitKepala;
    private BottomNavigationView bottomNav;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private ObatAdapter obatAdapter;
    private NotifikasiAdapter notifikasiAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Theme
        ThemeHelper.applyTheme(ThemeHelper.getSavedTheme(this));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Log.d(TAG, "🚀 MainActivity started");

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("ObatQuPrefs", MODE_PRIVATE);

        initializeViews();
        requestNecessaryPermissions();
        loadUserGreeting();
        setupBottomNavigation();
        loadData();

        logPermissionStatus();
    }

    private void initializeViews() {
        tvSapaan = findViewById(R.id.tv_sapaan);
        rvObatAktif = findViewById(R.id.rv_obat_aktif);
        rvNotifikasiTerdekat = findViewById(R.id.rv_notifikasi_terdekat);
        btnTambahObat = findViewById(R.id.btn_tambah_obat_home);
        btnAturNotifikasi = findViewById(R.id.btn_atur_notifikasi_home);
        btnTestAlarm = findViewById(R.id.btn_test_alarm);
        btnSettings = findViewById(R.id.btn_settings);
        bottomNav = findViewById(R.id.bottom_navigation);

        rvObatAktif.setLayoutManager(new LinearLayoutManager(this));
        rvNotifikasiTerdekat.setLayoutManager(new LinearLayoutManager(this));

        btnTambahObat.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TambahObatActivity.class))
        );

        btnAturNotifikasi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, NotifikasiActivity.class))
        );

        btnTestAlarm.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TestAlarmActivity.class))
        );

        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class))
        );

        // Panduan Kesehatan
        btnLihatSemuaPanduan = findViewById(R.id.btn_lihat_semua_panduan);
        cardPanduanDemam = findViewById(R.id.card_panduan_demam);
        cardPanduanBatuk = findViewById(R.id.card_panduan_batuk);
        cardPanduanFlu = findViewById(R.id.card_panduan_flu);
        cardPanduanSakitKepala = findViewById(R.id.card_panduan_sakit_kepala);

        cardPanduanDemam.setOnClickListener(v -> openHealthGuide("demam"));
        cardPanduanBatuk.setOnClickListener(v -> openHealthGuide("batuk"));
        cardPanduanFlu.setOnClickListener(v -> openHealthGuide("flu"));
        cardPanduanSakitKepala.setOnClickListener(v -> openHealthGuide("sakit_kepala"));

        btnLihatSemuaPanduan.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HealthGuideActivity.class))
        );
    }

    private void openHealthGuide(String category) {
        Intent intent = new Intent(MainActivity.this, HealthGuideActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    private void requestNecessaryPermissions() {
        Log.d(TAG, "📋 Checking permissions...");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE
                );
            } else {
                checkExactAlarmPermission();
            }
        } else {
            checkExactAlarmPermission();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            checkFullScreenIntentPermission();
        }

        requestBatteryOptimizationExemption();
    }

    private void checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                showExactAlarmPermissionDialog();
            }
        }
    }

    private void showExactAlarmPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("⏰ Izin Alarm Diperlukan")
                .setMessage("Aktifkan izin untuk alarm tepat waktu.")
                .setPositiveButton("Buka Pengaturan", (d, w) -> {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                })
                .setNegativeButton("Nanti", null)
                .show();
    }

    private void checkFullScreenIntentPermission() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (nm != null && !nm.canUseFullScreenIntent()) {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    private void requestBatteryOptimizationExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    private void logPermissionStatus() {
        Log.d(TAG, "📌 Permission check logged");
    }

    private void loadUserGreeting() {
        String userJson = sharedPreferences.getString("user", "");
        if (!userJson.isEmpty()) {
            user u = new Gson().fromJson(userJson, user.class);
            tvSapaan.setText("Hai " + u.getNamaPanggilan() + "!");
        } else tvSapaan.setText("Hai Pengguna!");
    }

    private void loadData() {
        obatAdapter = new ObatAdapter(dbHelper.getAllObat(), this);
        rvObatAktif.setAdapter(obatAdapter);

        notifikasiAdapter = new NotifikasiAdapter(dbHelper.getAllNotifikasi(), this);
        rvNotifikasiTerdekat.setAdapter(notifikasiAdapter);
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;

            if (id == R.id.nav_obat)
                startActivity(new Intent(this, DaftarObatActivity.class));
            else if (id == R.id.nav_notifikasi)
                startActivity(new Intent(this, NotifikasiActivity.class));
            else if (id == R.id.nav_riwayat)
                startActivity(new Intent(this, RiwayatKonsumsiActivity.class));
            else if (id == R.id.nav_profil)
                startActivity(new Intent(this, ProfilActivity.class));

            return true;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Intent serviceIntent = new Intent(this, NotificationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForegroundService(serviceIntent);
        else startService(serviceIntent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
