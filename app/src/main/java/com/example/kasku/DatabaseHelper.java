package com.example.kasku;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "CatatanKeuangan.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transaksi (id INTEGER PRIMARY KEY AUTOINCREMENT, tipe TEXT, jumlah REAL, keterangan TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS transaksi");
        onCreate(db);
    }

    public boolean tambahTransaksi(String tipe, double jumlah, String keterangan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("tipe", tipe);
        values.put("jumlah", jumlah);
        values.put("keterangan", keterangan);
        return db.insert("transaksi", null, values) != -1;
    }

    public double getTotalSaldo() {
        SQLiteDatabase db = this.getReadableDatabase();
        double in = 0, out = 0;
        Cursor cIn = db.rawQuery("SELECT SUM(jumlah) FROM transaksi WHERE tipe = 'Pemasukan'", null);
        if(cIn.moveToFirst()) in = cIn.getDouble(0);
        cIn.close();
        Cursor cOut = db.rawQuery("SELECT SUM(jumlah) FROM transaksi WHERE tipe = 'Pengeluaran'", null);
        if(cOut.moveToFirst()) out = cOut.getDouble(0);
        cOut.close();
        return in - out;
    }

    public ArrayList<TransaksiModel> getAllTransaksi() {
        ArrayList<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM transaksi ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransaksiModel(cursor.getString(1), cursor.getDouble(2), cursor.getString(3)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Fungsi khusus untuk Dashboard (Hanya ambil 5 data terbaru)
    public ArrayList<TransaksiModel> getRecentTransaksi() {
        ArrayList<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Gunakan LIMIT 5 agar Dashboard tidak penuh
        Cursor cursor = db.rawQuery("SELECT * FROM transaksi ORDER BY id DESC LIMIT 5", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransaksiModel(cursor.getString(1), cursor.getDouble(2), cursor.getString(3)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}