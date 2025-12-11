package com.example.obatqu.activity;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.obatqu.R;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.obat;
import com.example.obatqu.model.notifikasi;
import com.example.obatqu.receiver.AlarmReceiver;
import java.util.Calendar;

public class TambahObatActivity extends AppCompatActivity {
    private static final String TAG = "TambahObatActivity";

    private EditText etNamaObat, etDosis, etJamMinum, etFrekuensi, etPersediaan, etTanggalMulai;
    private Spinner spinnerBentukObat, spinnerStatusMakan;
    private Button btnSimpan;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_obat);

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupSpinners();
    }

    private void initializeViews() {
        etNamaObat = findViewById(R.id.et_nama_obat);
        spinnerBentukObat = findViewById(R.id.spinner_bentuk_obat);
        etDosis = findViewById(R.id.et_dosis);
        etJamMinum = findViewById(R.id.et_jam_minum);
        spinnerStatusMakan = findViewById(R.id.spinner_status_makan);
        etFrekuensi = findViewById(R.id.et_frekuensi);
        etPersediaan = findViewById(R.id.et_persediaan);
        etTanggalMulai = findViewById(R.id.et_tanggal_mulai);
        btnSimpan = findViewById(R.id.btn_simpan_obat);

        etJamMinum.setOnClickListener(v -> showTimePicker());
        etTanggalMulai.setOnClickListener(v -> showDatePicker());
        btnSimpan.setOnClickListener(v -> simpanObat());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> bentukAdapter = ArrayAdapter.createFromResource(this,
                R.array.bentuk_obat, android.R.layout.simple_spinner_item);
        bentukAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBentukObat.setAdapter(bentukAdapter);

        ArrayAdapter<CharSequence> makanAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_makan, android.R.layout.simple_spinner_item);
        makanAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusMakan.setAdapter(makanAdapter);
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String time = String.format("%02d:%02d", hourOfDay, minute);
            etJamMinum.setText(time);
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year);
            etTanggalMulai.setText(date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void simpanObat() {
        String namaObat = etNamaObat.getText().toString().trim();
        String jamMinum = etJamMinum.getText().toString().trim();
        String tanggalMulai = etTanggalMulai.getText().toString().trim();
        String persediaan = etPersediaan.getText().toString().trim();

        if (namaObat.isEmpty()) {
            Toast.makeText(this, "Nama obat tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        if (jamMinum.isEmpty()) {
            Toast.makeText(this, "Pilih jam minum", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tanggalMulai.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal mulai", Toast.LENGTH_SHORT).show();
            return;
        }

        if (persediaan.isEmpty()) {
            Toast.makeText(this, "Masukkan jumlah persediaan", Toast.LENGTH_SHORT).show();
            return;
        }

        obat obat = new obat(
                namaObat,
                spinnerBentukObat.getSelectedItem().toString(),
                etDosis.getText().toString(),
                jamMinum,
                spinnerStatusMakan.getSelectedItem().toString(),
                etFrekuensi.getText().toString(),
                Integer.parseInt(persediaan),
                tanggalMulai
        );

        long obatId = dbHelper.addObat(obat);

        if (obatId != -1) {
            // AUTO TAMBAH KE NOTIFIKASI dengan status aktif = true
            notifikasi notifikasi = new notifikasi(
                    (int) obatId,
                    namaObat,
                    jamMinum,
                    true  // Status aktif default true
            );

            long notifId = dbHelper.addNotifikasi(notifikasi);

            if (notifId != -1) {
                // SET ALARM OTOMATIS
                notifikasi.setId((int) notifId);
                setAlarmForNewObat(notifikasi);

                Toast.makeText(this, "✓ Obat & Alarm berhasil disimpan", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "✅ Obat dan alarm berhasil dibuat untuk: " + namaObat + " pada jam " + jamMinum);
            } else {
                Toast.makeText(this, "Obat disimpan, tapi notifikasi gagal", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "❌ Gagal membuat notifikasi untuk obat: " + namaObat);
            }

            finish();
        } else {
            Toast.makeText(this, "Gagal menyimpan obat", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "❌ Gagal menyimpan obat");
        }
    }

    /**
     * Set alarm untuk obat baru yang ditambahkan
     */
    private void setAlarmForNewObat(notifikasi n) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager == null) {
                Log.e(TAG, "❌ AlarmManager is null");
                return;
            }

            String[] timeParts = n.getJamNotifikasi().split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            // Jika waktu sudah lewat hari ini, jadwalkan untuk besok
            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.putExtra("obat_id", n.getId());
            intent.putExtra("nama_obat", n.getNamaObat());
            intent.putExtra("jam", n.getJamNotifikasi());
            intent.setAction("com.example.obatqu.ALARM_" + n.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    n.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setRepeating(
                            AlarmManager.RTC_WAKEUP,
                            calendar.getTimeInMillis(),
                            AlarmManager.INTERVAL_DAY,
                            pendingIntent
                    );
                    Log.d(TAG, "✅ Alarm set for: " + n.getNamaObat() + " at " + n.getJamNotifikasi());
                }
            } else {
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                );
                Log.d(TAG, "✅ Alarm set for: " + n.getNamaObat() + " at " + n.getJamNotifikasi());
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error setting alarm", e);
        }
    }
}