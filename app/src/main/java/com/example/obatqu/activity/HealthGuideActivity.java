package com.example.obatqu.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.obatqu.R;

public class HealthGuideActivity extends AppCompatActivity {

    private TextView tvTitle, tvTips, tvMedicines, tvWarning;
    private ImageView imgIcon, btnBack;
    private LinearLayout layoutDetail, layoutHome;
    private String currentCategory = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_guide);

        // Inisialisasi views
        layoutHome = findViewById(R.id.layout_home);
        layoutDetail = findViewById(R.id.layout_detail);

        // Detail views
        tvTitle = findViewById(R.id.tv_category_title);
        tvTips = findViewById(R.id.tv_tips_content);
        tvMedicines = findViewById(R.id.tv_medicines_content);
        tvWarning = findViewById(R.id.tv_warning_content);
        imgIcon = findViewById(R.id.img_category_icon);
        btnBack = findViewById(R.id.btn_back);

        // Setup click listeners untuk setiap card
        setupCardClick(R.id.card_demam, "demam");
        setupCardClick(R.id.card_batuk, "batuk");
        setupCardClick(R.id.card_flu, "flu");
        setupCardClick(R.id.card_sakit_kepala, "sakit_kepala");
        setupCardClick(R.id.card_sakit_perut, "sakit_perut");
        setupCardClick(R.id.card_alergi, "alergi");

        // Back button (UI)
        btnBack.setOnClickListener(v -> showHome());

        // ================================
        // 🔥 ANDROIDX NEW BACK BEHAVIOR
        // ================================
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (layoutDetail.getVisibility() == View.VISIBLE) {
                    showHome(); // kembali ke menu utama
                } else {
                    finish(); // tutup activity
                }
            }
        });
    }

    private void setupCardClick(int cardId, String category) {
        CardView card = findViewById(cardId);
        card.setOnClickListener(v -> showDetail(category));
    }

    private void showHome() {
        layoutHome.setVisibility(View.VISIBLE);
        layoutDetail.setVisibility(View.GONE);
    }

    private void showDetail(String category) {
        currentCategory = category;

        layoutHome.setVisibility(View.GONE);
        layoutDetail.setVisibility(View.VISIBLE);

        // Load data berdasarkan kategori
        loadCategoryData(category);
    }

    private void loadCategoryData(String category) {
        switch (category) {
            case "demam":
                tvTitle.setText("Panduan Demam");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsDemam());
                tvMedicines.setText(getMedicinesDemam());
                tvWarning.setText("⚠ Hindari kombinasi Paracetamol + Ibuprofen tanpa konsultasi dokter");
                break;

            case "batuk":
                tvTitle.setText("Panduan Batuk");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsBatuk());
                tvMedicines.setText(getMedicinesBatuk());
                tvWarning.setText("⚠ Jangan kombinasikan obat batuk berdahak dengan obat batuk kering");
                break;

            case "flu":
                tvTitle.setText("Panduan Flu");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsFlu());
                tvMedicines.setText(getMedicinesFlu());
                tvWarning.setText("⚠ Hindari minum obat flu bersamaan dengan obat tidur");
                break;

            case "sakit_kepala":
                tvTitle.setText("Panduan Sakit Kepala");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsSakitKepala());
                tvMedicines.setText(getMedicinesSakitKepala());
                tvWarning.setText("⚠ Konsultasikan ke dokter jika sakit kepala lebih dari 3 hari");
                break;

            case "sakit_perut":
                tvTitle.setText("Panduan Sakit Perut");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsSakitPerut());
                tvMedicines.setText(getMedicinesSakitPerut());
                tvWarning.setText("⚠ Jangan minum bersamaan dengan susu atau antasida lain");
                break;

            case "alergi":
                tvTitle.setText("Panduan Alergi");
                imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                tvTips.setText(getTipsAlergi());
                tvMedicines.setText(getMedicinesAlergi());
                tvWarning.setText("⚠ Hindari kombinasi dengan obat antihistamin lain");
                break;
        }
    }

    // Methods untuk Tips
    private String getTipsDemam() {
        return "1. Istirahat yang cukup minimal 8 jam\n\n" +
                "2. Minum air putih 2-3 liter per hari\n\n" +
                "3. Kompres dengan air hangat, bukan air dingin\n\n" +
                "4. Kenakan pakaian yang nyaman dan menyerap keringat";
    }

    private String getTipsBatuk() {
        return "1. Minum air hangat dengan madu dan lemon\n\n" +
                "2. Hindari makanan/minuman dingin\n\n" +
                "3. Gunakan humidifier di ruangan\n\n" +
                "4. Istirahat vokal, kurangi berbicara";
    }

    private String getTipsFlu() {
        return "1. Konsumsi vitamin C 1000mg per hari\n\n" +
                "2. Jaga kebersihan dengan cuci tangan\n\n" +
                "3. Gunakan masker saat beraktivitas\n\n" +
                "4. Konsumsi makanan bergizi tinggi";
    }

    private String getTipsSakitKepala() {
        return "1. Istirahat di ruangan yang tenang dan gelap\n\n" +
                "2. Pijat ringan di area pelipis\n\n" +
                "3. Hindari layar gadget terlalu lama\n\n" +
                "4. Minum air putih yang cukup";
    }

    private String getTipsSakitPerut() {
        return "1. Konsumsi makanan yang mudah dicerna\n\n" +
                "2. Hindari makanan pedas dan berminyak\n\n" +
                "3. Minum air jahe hangat\n\n" +
                "4. Kompres hangat di area perut";
    }

    private String getTipsAlergi() {
        return "1. Identifikasi dan hindari pemicu alergi\n\n" +
                "2. Jaga kebersihan lingkungan rumah\n\n" +
                "3. Gunakan masker saat keluar rumah\n\n" +
                "4. Cuci tangan dan wajah setelah beraktivitas";
    }

    // Methods untuk Medicines
    private String getMedicinesDemam() {
        return "💊 Paracetamol 500mg\n" +
                "Dosis: 3x sehari setelah makan\n" +
                "⚠ Jangan melebihi 4000mg/hari\n\n" +
                "💊 Ibuprofen 400mg\n" +
                "Dosis: 3x sehari setelah makan\n" +
                "⚠ Hindari jika ada masalah lambung";
    }

    private String getMedicinesBatuk() {
        return "💊 OBH Combi Batuk\n" +
                "Dosis: 3x sehari 1 sendok makan\n" +
                "⚠ Tidak untuk anak dibawah 6 tahun\n\n" +
                "💊 Ambroxol 30mg\n" +
                "Dosis: 3x sehari setelah makan\n" +
                "⚠ Hentikan jika batuk membaik";
    }

    private String getMedicinesFlu() {
        return "💊 Decolgen\n" +
                "Dosis: 3x sehari 1 tablet\n" +
                "⚠ Dapat menyebabkan kantuk\n\n" +
                "💊 Vitamin C 1000mg\n" +
                "Dosis: 1x sehari\n" +
                "⚠ Sebaiknya diminum pagi hari";
    }

    private String getMedicinesSakitKepala() {
        return "💊 Paracetamol 500mg\n" +
                "Dosis: 3x sehari bila perlu\n" +
                "⚠ Maksimal 3 tablet/hari\n\n" +
                "💊 Bodrex Extra\n" +
                "Dosis: Bila perlu, maksimal 3x sehari\n" +
                "⚠ Hindari konsumsi jangka panjang";
    }

    private String getMedicinesSakitPerut() {
        return "💊 Promag Tablet\n" +
                "Dosis: 3x sehari sebelum makan\n" +
                "⚠ Kunyah sebelum ditelan\n\n" +
                "💊 Buscopan\n" +
                "Dosis: 3x sehari\n" +
                "⚠ Dapat menyebabkan mulut kering";
    }

    private String getMedicinesAlergi() {
        return "💊 Cetirizine 10mg\n" +
                "Dosis: 1x sehari malam\n" +
                "⚠ Dapat menyebabkan kantuk\n\n" +
                "💊 Loratadine 10mg\n" +
                "Dosis: 1x sehari\n" +
                "⚠ Tidak menyebabkan kantuk";
    }

}
