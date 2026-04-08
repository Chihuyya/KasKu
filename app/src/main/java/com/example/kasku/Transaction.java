package com.example.kasku;

public class Transaction {
    public String title, desc, amount;
    public boolean isIncome; // true = Pemasukan (Hijau), false = Pengeluaran (Merah)

    public Transaction(String title, String desc, String amount, boolean isIncome) {
        this.title = title;
        this.desc = desc;
        this.amount = amount;
        this.isIncome = isIncome;
    }
}