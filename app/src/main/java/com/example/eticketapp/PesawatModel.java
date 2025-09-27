package com.example.eticketapp;

public class PesawatModel {
    private int id;
    private String maskapai;
    private String asal;
    private String tujuan;
    private String tanggal;
    private String jam;
    private int harga;

    public PesawatModel(int id, String maskapai, String asal, String tujuan, String tanggal, String jam, int harga) {
        this.id = id;
        this.maskapai = maskapai;
        this.asal = asal;
        this.tujuan = tujuan;
        this.tanggal = tanggal;
        this.jam = jam;
        this.harga = harga;
    }

    // Getter methods
    public int getId() { return id; }
    public String getMaskapai() { return maskapai; }
    public String getAsal() { return asal; }
    public String getTujuan() { return tujuan; }
    public String getTanggal() { return tanggal; }
    public String getJam() { return jam; }
    public int getHarga() { return harga; }

    // Setter methods (jika diperlukan)
    public void setMaskapai(String maskapai) { this.maskapai = maskapai; }
    public void setAsal(String asal) { this.asal = asal; }
    public void setTujuan(String tujuan) { this.tujuan = tujuan; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public void setJam(String jam) { this.jam = jam; }
    public void setHarga(int harga) { this.harga = harga; }
}