package com.example.obatqu.activity;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.obatqu.R;
import com.example.obatqu.adapter.NotifikasiAdapter;
import com.example.obatqu.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NotifikasiActivity extends AppCompatActivity {
    private RecyclerView rvNotifikasi;
    private Button btnTambahNotifikasi;
    private DatabaseHelper dbHelper;
    private NotifikasiAdapter adapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifikasi);

        dbHelper = new DatabaseHelper(this);
        rvNotifikasi = findViewById(R.id.rv_notifikasi_obat);
        btnTambahNotifikasi = findViewById(R.id.btn_tambah_notifikasi);
        bottomNav = findViewById(R.id.bottom_navigation);

        rvNotifikasi.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNavigation();
        loadNotifikasi();

        btnTambahNotifikasi.setOnClickListener(v -> {
            // Redirect ke tambah obat baru
            startActivity(new android.content.Intent(NotifikasiActivity.this, TambahObatActivity.class));
        });
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new android.content.Intent(NotifikasiActivity.this, MainActivity.class));
                return true;
            } else if (itemId == R.id.nav_obat) {
                startActivity(new android.content.Intent(NotifikasiActivity.this, DaftarObatActivity.class));
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                return true;
            } else if (itemId == R.id.nav_riwayat) {
                startActivity(new android.content.Intent(NotifikasiActivity.this, RiwayatKonsumsiActivity.class));
                return true;
            } else if (itemId == R.id.nav_profil) {
                startActivity(new android.content.Intent(NotifikasiActivity.this, ProfilActivity.class));
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_notifikasi);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifikasi();
    }

    private void loadNotifikasi() {
        adapter = new NotifikasiAdapter(dbHelper.getAllNotifikasi(), this);
        rvNotifikasi.setAdapter(adapter);
    }
}