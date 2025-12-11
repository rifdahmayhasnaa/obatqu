package com.example.obatqu.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.obatqu.R;
import com.example.obatqu.adapter.ObatAdapter;
import com.example.obatqu.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DaftarObatActivity extends AppCompatActivity {
    private RecyclerView rvDaftarObat;
    private Button btnTambahObat;
    private DatabaseHelper dbHelper;
    private ObatAdapter adapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_obat);

        dbHelper = new DatabaseHelper(this);
        rvDaftarObat = findViewById(R.id.rv_daftar_obat);
        btnTambahObat = findViewById(R.id.btn_tambah_obat);
        bottomNav = findViewById(R.id.bottom_navigation);

        rvDaftarObat.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNavigation();
        loadObat();

        btnTambahObat.setOnClickListener(v -> {
            Intent intent = new Intent(DaftarObatActivity.this, TambahObatActivity.class);
            startActivity(intent);
        });
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(DaftarObatActivity.this, MainActivity.class));
                return true;
            } else if (itemId == R.id.nav_obat) {
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                startActivity(new Intent(DaftarObatActivity.this, NotifikasiActivity.class));
                return true;
            } else if (itemId == R.id.nav_riwayat) {
                startActivity(new Intent(DaftarObatActivity.this, RiwayatKonsumsiActivity.class));
                return true;
            } else if (itemId == R.id.nav_profil) {
                startActivity(new Intent(DaftarObatActivity.this, ProfilActivity.class));
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_obat);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObat();
    }

    private void loadObat() {
        adapter = new ObatAdapter(dbHelper.getAllObat(), this);
        rvDaftarObat.setAdapter(adapter);
    }
}