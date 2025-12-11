package com.example.obatqu.model;

public class RiwayatKonsumsi {
    private int id;
    private String namaObat;
    private String jamKonsumsi;
    private String dosis;
    private int sisaKonsumsi;
    private String tanggal;

    public RiwayatKonsumsi(String namaObat, String jamKonsumsi, String dosis,
                           int sisaKonsumsi, String tanggal) {
        this.namaObat = namaObat;
        this.jamKonsumsi = jamKonsumsi;
        this.dosis = dosis;
        this.sisaKonsumsi = sisaKonsumsi;
        this.tanggal = tanggal;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getJamKonsumsi() { return jamKonsumsi; }
    public void setJamKonsumsi(String jamKonsumsi) { this.jamKonsumsi = jamKonsumsi; }

    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }

    public int getSisaKonsumsi() { return sisaKonsumsi; }
    public void setSisaKonsumsi(int sisaKonsumsi) { this.sisaKonsumsi = sisaKonsumsi; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
}