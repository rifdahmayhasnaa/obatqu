package com.example.obatqu.model;

public class obat {
    private int id;
    private String namaObat;
    private String bentukObat;
    private String dosis;
    private String jamMinum;
    private String statusMakan;
    private String frekuensi;
    private int persediaan;
    private String tanggalMulai;

    public obat(String namaObat, String bentukObat, String dosis, String jamMinum,
                String statusMakan, String frekuensi, int persediaan, String tanggalMulai) {
        this.namaObat = namaObat;
        this.bentukObat = bentukObat;
        this.dosis = dosis;
        this.jamMinum = jamMinum;
        this.statusMakan = statusMakan;
        this.frekuensi = frekuensi;
        this.persediaan = persediaan;
        this.tanggalMulai = tanggalMulai;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getBentukObat() { return bentukObat; }
    public void setBentukObat(String bentukObat) { this.bentukObat = bentukObat; }

    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }

    public String getJamMinum() { return jamMinum; }
    public void setJamMinum(String jamMinum) { this.jamMinum = jamMinum; }

    public String getStatusMakan() { return statusMakan; }
    public void setStatusMakan(String statusMakan) { this.statusMakan = statusMakan; }

    public String getFrekuensi() { return frekuensi; }
    public void setFrekuensi(String frekuensi) { this.frekuensi = frekuensi; }

    public int getPersediaan() { return persediaan; }
    public void setPersediaan(int persediaan) { this.persediaan = persediaan; }

    public String getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(String tanggalMulai) { this.tanggalMulai = tanggalMulai; }
}