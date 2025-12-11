package com.example.obatqu.activity;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.obatqu.R;
import com.example.obatqu.model.user;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfilActivity extends AppCompatActivity {
    private static final String TAG = "ProfilActivity";
    private static final String PREFS_NAME = "ObatQuPrefs";
    private static final String KEY_USER = "user";
    private static final String KEY_PROFILE_IMAGE = "profile_image";

    private ImageView ivProfilePic;
    private ImageButton btnUbahFoto;
    private TextView tvNamaPanggilan, tvJenisKelamin;
    private EditText etEmail, etTelepon, etTahunLahir, etBeratBadan;
    private Button btnSimpan;
    private SharedPreferences sharedPreferences;
    private user currentUser;
    private BottomNavigationView bottomNav;

    // Activity Result Launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initializeActivityLaunchers();
        initializeViews();
        loadUserData();
        loadProfileImage();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
        loadUserData();
        loadProfileImage();
    }

    private void initializeActivityLaunchers() {
        // Launcher untuk galeri
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            InputStream inputStream = getContentResolver().openInputStream(imageUri);
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            saveProfileImage(bitmap);
                        } catch (Exception e) {
                            Log.e(TAG, "Error loading image from gallery", e);
                            Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Launcher untuk kamera
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        if (bitmap != null) {
                            saveProfileImage(bitmap);
                        }
                    }
                }
        );

        // Launcher untuk permission
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(this, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void initializeViews() {
        ivProfilePic = findViewById(R.id.iv_profile_pic);
        btnUbahFoto = findViewById(R.id.btn_ubah_foto);
        tvNamaPanggilan = findViewById(R.id.tv_nama_panggilan);
        etEmail = findViewById(R.id.et_email);
        etTelepon = findViewById(R.id.et_telepon);
        etTahunLahir = findViewById(R.id.et_tahun_lahir);
        tvJenisKelamin = findViewById(R.id.tv_jenis_kelamin);
        etBeratBadan = findViewById(R.id.et_berat_badan);
        btnSimpan = findViewById(R.id.btn_simpan_profil);
        bottomNav = findViewById(R.id.bottom_navigation);

        btnSimpan.setOnClickListener(v -> simpanPerubahan());
        btnUbahFoto.setOnClickListener(v -> showImagePickerDialog());
        ivProfilePic.setOnClickListener(v -> showImagePickerDialog());
    }

    private void showImagePickerDialog() {
        String[] options = {"Ambil Foto", "Pilih dari Galeri", "Batal"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Foto Profil");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    checkCameraPermissionAndOpen();
                    break;
                case 1:
                    openGallery();
                    break;
                case 2:
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(this, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(galleryIntent);
    }

    private void saveProfileImage(Bitmap bitmap) {
        try {
            // Resize bitmap untuk menghemat memory
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 400, 400, true);

            // Konversi ke Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] imageBytes = baos.toByteArray();
            String encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            // Simpan ke SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_PROFILE_IMAGE, encodedImage);
            boolean success = editor.commit();

            if (success) {
                // Tampilkan di ImageView dengan clip circular
                ivProfilePic.setImageBitmap(resizedBitmap);
                ivProfilePic.setClipToOutline(true);
                Toast.makeText(this, "✓ Foto profil berhasil diubah", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Profile image saved successfully");
            } else {
                Log.e(TAG, "Failed to save profile image");
                Toast.makeText(this, "Gagal menyimpan foto", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error saving profile image", e);
            Toast.makeText(this, "Gagal menyimpan foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProfileImage() {
        String encodedImage = sharedPreferences.getString(KEY_PROFILE_IMAGE, "");
        if (!encodedImage.isEmpty()) {
            try {
                byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                ivProfilePic.setImageBitmap(bitmap);
                ivProfilePic.setClipToOutline(true);
                Log.d(TAG, "Profile image loaded successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error loading profile image", e);
                ivProfilePic.setImageResource(R.drawable.ic_profile_default);
            }
        } else {
            ivProfilePic.setImageResource(R.drawable.ic_profile_default);
        }
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                saveDataSilently(); // Simpan dulu sebelum pindah
                startActivity(new Intent(ProfilActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_obat) {
                saveDataSilently();
                startActivity(new Intent(ProfilActivity.this, DaftarObatActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                saveDataSilently();
                startActivity(new Intent(ProfilActivity.this, NotifikasiActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_riwayat) {
                saveDataSilently();
                startActivity(new Intent(ProfilActivity.this, RiwayatKonsumsiActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profil) {
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_profil);
    }

    private void loadUserData() {
        String userJson = sharedPreferences.getString(KEY_USER, "");
        Log.d(TAG, "Loading user data: " + userJson);

        if (!userJson.isEmpty()) {
            try {
                currentUser = new Gson().fromJson(userJson, user.class);

                // Set data ke views
                if (currentUser != null) {
                    if (currentUser.getNamaPanggilan() != null) {
                        tvNamaPanggilan.setText(currentUser.getNamaPanggilan());
                    } else {
                        tvNamaPanggilan.setText("User");
                    }

                    if (currentUser.getJenisKelamin() != null) {
                        tvJenisKelamin.setText(currentUser.getJenisKelamin());
                    } else {
                        tvJenisKelamin.setText("-");
                    }

                    if (currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()) {
                        etEmail.setText(currentUser.getEmail());
                    }

                    if (currentUser.getNomorTelepon() != null && !currentUser.getNomorTelepon().isEmpty()) {
                        etTelepon.setText(currentUser.getNomorTelepon());
                    }

                    if (currentUser.getTahunLahir() != null && !currentUser.getTahunLahir().isEmpty()) {
                        etTahunLahir.setText(currentUser.getTahunLahir());
                    }

                    if (currentUser.getBeratBadan() > 0) {
                        etBeratBadan.setText(String.valueOf(currentUser.getBeratBadan()));
                    }

                    Log.d(TAG, "User data loaded successfully");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parsing user data", e);
                currentUser = new user(); // Buat user baru jika error
                Toast.makeText(this, "Error memuat data, membuat profil baru", Toast.LENGTH_SHORT).show();
            }
        } else {
            // PENTING: Jika tidak ada data, buat user baru
            Log.w(TAG, "No user data found, creating new user object");
            currentUser = new user();
            tvNamaPanggilan.setText("User");
            tvJenisKelamin.setText("-");
        }
    }

    private void simpanPerubahan() {
        // PENTING: Buat user baru jika belum ada
        if (currentUser == null) {
            Log.w(TAG, "currentUser was null, creating new user");
            currentUser = new user();
        }

        // Ambil data dari EditText
        String email = etEmail.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String tahunLahir = etTahunLahir.getText().toString().trim();
        String beratStr = etBeratBadan.getText().toString().trim();

        // Ambil data dari TextView yang tidak bisa diedit
        String namaPanggilan = tvNamaPanggilan.getText().toString();
        String jenisKelamin = tvJenisKelamin.getText().toString();

        // Update semua data user
        currentUser.setNamaPanggilan(namaPanggilan);
        currentUser.setJenisKelamin(jenisKelamin);
        currentUser.setEmail(email);
        currentUser.setNomorTelepon(telepon);
        currentUser.setTahunLahir(tahunLahir);

        // Parse berat badan
        if (!beratStr.isEmpty()) {
            try {
                float berat = Float.parseFloat(beratStr);
                currentUser.setBeratBadan(berat);
            } catch (NumberFormatException e) {
                Log.e(TAG, "Invalid weight format", e);
                Toast.makeText(this, "Format berat badan tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            currentUser.setBeratBadan(0);
        }

        // Simpan ke SharedPreferences
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String userJson = new Gson().toJson(currentUser);
            editor.putString(KEY_USER, userJson);
            boolean success = editor.commit();

            Log.d(TAG, "Saving user data: " + userJson);
            Log.d(TAG, "Save success: " + success);

            if (success) {
                // Verifikasi data tersimpan
                String savedData = sharedPreferences.getString(KEY_USER, "");
                Log.d(TAG, "Verification - Saved data: " + savedData);
                Toast.makeText(this, "✓ Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal menyimpan profil", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving user data", e);
            Toast.makeText(this, "Error menyimpan data", Toast.LENGTH_SHORT).show();
        }
    }

    // Method untuk simpan tanpa Toast (digunakan saat pindah activity)
    private void saveDataSilently() {
        // PENTING: Buat user baru jika belum ada
        if (currentUser == null) {
            Log.w(TAG, "Cannot save - currentUser is null, creating new user");
            currentUser = new user();
        }

        try {
            // Ambil data dari EditText
            String email = etEmail.getText().toString().trim();
            String telepon = etTelepon.getText().toString().trim();
            String tahunLahir = etTahunLahir.getText().toString().trim();
            String beratStr = etBeratBadan.getText().toString().trim();

            // Ambil data dari TextView
            String namaPanggilan = tvNamaPanggilan.getText().toString();
            String jenisKelamin = tvJenisKelamin.getText().toString();

            // Update semua data user
            currentUser.setNamaPanggilan(namaPanggilan);
            currentUser.setJenisKelamin(jenisKelamin);
            currentUser.setEmail(email);
            currentUser.setNomorTelepon(telepon);
            currentUser.setTahunLahir(tahunLahir);

            // Parse berat badan
            if (!beratStr.isEmpty()) {
                try {
                    float berat = Float.parseFloat(beratStr);
                    currentUser.setBeratBadan(berat);
                } catch (NumberFormatException e) {
                    Log.w(TAG, "Invalid weight format during silent save", e);
                }
            } else {
                currentUser.setBeratBadan(0);
            }

            // Simpan ke SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String userJson = new Gson().toJson(currentUser);
            editor.putString(KEY_USER, userJson);
            boolean success = editor.commit();

            Log.d(TAG, "Silent save - Data: " + userJson);
            Log.d(TAG, "Silent save - Success: " + success);
        } catch (Exception e) {
            Log.e(TAG, "Error during silent save", e);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause called");
        saveDataSilently();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop called");
        saveDataSilently();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy called");
    }
}