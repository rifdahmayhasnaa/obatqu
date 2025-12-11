package com.example.obatqu.model;

public class user {
    private String namaPanggilan;
    private String jenisKelamin;
    private String email;
    private String nomorTelepon;
    private String tahunLahir;
    private float beratBadan;
    private String fotoProfil;

    public user() {
    }

    public user(String namaPanggilan, String jenisKelamin) {
        this.namaPanggilan = namaPanggilan;
        this.jenisKelamin = jenisKelamin;
    }

    // Getters and Setters
    public String getNamaPanggilan() { return namaPanggilan; }
    public void setNamaPanggilan(String namaPanggilan) { this.namaPanggilan = namaPanggilan; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNomorTelepon() { return nomorTelepon; }
    public void setNomorTelepon(String nomorTelepon) { this.nomorTelepon = nomorTelepon; }

    public String getTahunLahir() { return tahunLahir; }
    public void setTahunLahir(String tahunLahir) { this.tahunLahir = tahunLahir; }

    public float getBeratBadan() { return beratBadan; }
    public void setBeratBadan(float beratBadan) { this.beratBadan = beratBadan; }

    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String fotoProfil) { this.fotoProfil = fotoProfil; }
}