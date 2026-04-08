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
    public static final String TABLE_NAME = "transaksi";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TIPE = "tipe";
    public static final String COLUMN_JUMLAH = "jumlah";
    public static final String COLUMN_KETERANGAN = "keterangan";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TIPE + " TEXT, " +
                COLUMN_JUMLAH + " REAL, " +
                COLUMN_KETERANGAN + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // METHOD INI YANG HILANG/MERAH TADI:
    public boolean tambahTransaksi(String tipe, double jumlah, String keterangan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TIPE, tipe);
        values.put(COLUMN_JUMLAH, jumlah);
        values.put(COLUMN_KETERANGAN, keterangan);
        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    public double getTotalSaldo() {
        SQLiteDatabase db = this.getReadableDatabase();
        double pemasukan = 0, pengeluaran = 0;

        // Hitung Pemasukan
        Cursor cIn = db.rawQuery("SELECT SUM(" + COLUMN_JUMLAH + ") FROM " + TABLE_NAME + " WHERE " + COLUMN_TIPE + " = 'Pemasukan'", null);
        if(cIn.moveToFirst()) pemasukan = cIn.getDouble(0);
        cIn.close();

        // Hitung Pengeluaran
        Cursor cOut = db.rawQuery("SELECT SUM(" + COLUMN_JUMLAH + ") FROM " + TABLE_NAME + " WHERE " + COLUMN_TIPE + " = 'Pengeluaran'", null);
        if(cOut.moveToFirst()) pengeluaran = cOut.getDouble(0);
        cOut.close();

        return pemasukan - pengeluaran;
    }

    public ArrayList<TransaksiModel> getAllTransaksi() {
        ArrayList<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_ID + " DESC", null);
            if (cursor.moveToFirst()) {
                do {
                    list.add(new TransaksiModel(
                            cursor.getString(1),
                            cursor.getDouble(2),
                            cursor.getString(3)
                    ));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}