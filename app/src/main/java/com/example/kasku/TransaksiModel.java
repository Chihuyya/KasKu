package com.example.kasku;

public class TransaksiModel {
    private String tipe;
    private double jumlah;
    private String keterangan;
    private String tanggal; // Tambahan variabel tanggal

    public TransaksiModel(String tipe, double jumlah, String keterangan, String tanggal) {
        this.tipe = tipe;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
        this.tanggal = tanggal;
    }

    public String getTipe() { return tipe; }
    public double getJumlah() { return jumlah; }
    public String getKeterangan() { return keterangan; }
    public String getTanggal() { return tanggal; } // Getter baru
}