package com.example.kasku;

public class TransaksiModel {
    private String tipe;
    private double jumlah;
    private String keterangan;

    public TransaksiModel(String tipe, double jumlah, String keterangan) {
        this.tipe = tipe;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
    }

    public String getTipe() { return tipe; }
    public double getJumlah() { return jumlah; }
    public String getKeterangan() { return keterangan; }
}