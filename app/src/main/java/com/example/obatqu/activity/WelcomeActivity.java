package com.example.obatqu.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.obatqu.R;

public class WelcomeActivity extends AppCompatActivity {
    private Button btnMasuk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        btnMasuk = findViewById(R.id.btn_masuk);
        btnMasuk.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, ProfileSetupActivity.class);
            startActivity(intent);
            finish();
        });
    }
}