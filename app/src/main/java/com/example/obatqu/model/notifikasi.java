package com.example.obatqu.model;

public class notifikasi {
    private int id;
    private int obatId;
    private String namaObat;
    private String jamNotifikasi;
    private boolean statusAktif;

    public notifikasi(int obatId, String namaObat, String jamNotifikasi, boolean statusAktif) {
        this.obatId = obatId;
        this.namaObat = namaObat;
        this.jamNotifikasi = jamNotifikasi;
        this.statusAktif = statusAktif;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getObatId() { return obatId; }
    public void setObatId(int obatId) { this.obatId = obatId; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getJamNotifikasi() { return jamNotifikasi; }
    public void setJamNotifikasi(String jamNotifikasi) { this.jamNotifikasi = jamNotifikasi; }

    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }
}