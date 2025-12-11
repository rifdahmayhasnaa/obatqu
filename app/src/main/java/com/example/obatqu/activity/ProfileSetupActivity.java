package com.example.obatqu.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.obatqu.R;
import com.example.obatqu.model.user;
import com.example.obatqu.model.user;
import com.google.gson.Gson;

public class ProfileSetupActivity extends AppCompatActivity {
    private EditText etNamaPanggilan;
    private RadioGroup rgJenisKelamin;
    private RadioButton rbLakiLaki, rbPerempuan;
    private Button btnLanjut;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        sharedPreferences = getSharedPreferences("ObatQuPrefs", MODE_PRIVATE);

        etNamaPanggilan = findViewById(R.id.et_nama_panggilan);
        rgJenisKelamin = findViewById(R.id.rg_jenis_kelamin);
        rbLakiLaki = findViewById(R.id.rb_laki_laki);
        rbPerempuan = findViewById(R.id.rb_perempuan);
        btnLanjut = findViewById(R.id.btn_lanjut);

        btnLanjut.setOnClickListener(v -> simpanProfil());
    }

    private void simpanProfil() {
        String namaPanggilan = etNamaPanggilan.getText().toString().trim();

        if (namaPanggilan.isEmpty()) {
            Toast.makeText(this, "Nama panggilan tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        String jenisKelamin = rbLakiLaki.isChecked() ? "Laki-laki" :
                rbPerempuan.isChecked() ? "Perempuan" : "";

        if (jenisKelamin.isEmpty()) {
            Toast.makeText(this, "Pilih jenis kelamin", Toast.LENGTH_SHORT).show();
            return;
        }

        user user = new user(namaPanggilan, jenisKelamin);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user", new Gson().toJson(user));
        editor.putBoolean("isLoggedIn", true);
        editor.apply();

        Intent intent = new Intent(ProfileSetupActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}