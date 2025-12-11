package com.example.obatqu.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.obatqu.R;
import com.example.obatqu.adapter.RiwayatAdapter;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.RiwayatKonsumsi;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Calendar;
import java.util.List;

public class RiwayatKonsumsiActivity extends AppCompatActivity {
    private RecyclerView rvRiwayat;
    private Spinner spinnerBulan;
    private LinearLayout layoutEmpty;
    private DatabaseHelper dbHelper;
    private RiwayatAdapter adapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat_konsumsi);

        dbHelper = new DatabaseHelper(this);
        rvRiwayat = findViewById(R.id.rv_riwayat);
        spinnerBulan = findViewById(R.id.spinner_bulan);
        layoutEmpty = findViewById(R.id.layout_empty);
        bottomNav = findViewById(R.id.bottom_navigation);

        rvRiwayat.setLayoutManager(new LinearLayoutManager(this));

        setupBulanSpinner();
        setupBottomNavigation();
        loadRiwayat();
    }

    private void setupBulanSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.nama_bulan,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBulan.setAdapter(adapter);

        // Set current month
        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);
        spinnerBulan.setSelection(currentMonth);

        spinnerBulan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadRiwayat();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_riwayat);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(RiwayatKonsumsiActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_obat) {
                startActivity(new Intent(RiwayatKonsumsiActivity.this, DaftarObatActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                startActivity(new Intent(RiwayatKonsumsiActivity.this, NotifikasiActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_riwayat) {
                return true;
            } else if (itemId == R.id.nav_profil) {
                startActivity(new Intent(RiwayatKonsumsiActivity.this, ProfilActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadRiwayat() {
        try {
            int bulan = spinnerBulan.getSelectedItemPosition() + 1;
            List<RiwayatKonsumsi> riwayatList = dbHelper.getRiwayatByBulan(bulan);

            if (riwayatList.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvRiwayat.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                rvRiwayat.setVisibility(View.VISIBLE);
                adapter = new RiwayatAdapter(riwayatList, this);
                rvRiwayat.setAdapter(adapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRiwayat();
    }
}