package com.example.kasku;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "CatatanKeuangan.db";
    // Versi 3 untuk tambah tabel users dan history login
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tabel Transaksi Lama
        db.execSQL("CREATE TABLE transaksi (id INTEGER PRIMARY KEY AUTOINCREMENT, tipe TEXT, jumlah REAL, keterangan TEXT, tanggal TEXT)");
        // Tabel Users Baru
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, email TEXT, phone TEXT, password TEXT)");
        // Tabel History Login
        db.execSQL("CREATE TABLE login_history (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, email TEXT, login_time TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS transaksi");
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS login_history");
        onCreate(db);
    }

    // ================= FITUR AUTH / USERS =================

    // 1. Fungsi Sign Up / Register
    public boolean registerUser(String username, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("email", email);
        values.put("phone", phone);
        values.put("password", password);
        return db.insert("users", null, values) != -1;
    }

    // 2. Fungsi Login (Cek Username & Password)
    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username=? AND password=?", new String[]{username, password});
        boolean isValid = cursor.getCount() > 0;
        cursor.close();
        return isValid;
    }

    // 3. Ambil Email User berdasarkan Username (untuk History)
    public String getUserEmail(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT email FROM users WHERE username=?", new String[]{username});
        String email = "";
        if (cursor.moveToFirst()) email = cursor.getString(0);
        cursor.close();
        return email;
    }

    // 4. Catat History Login
    public void recordLogin(String username, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("email", email);

        String currentTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        values.put("login_time", currentTime);

        db.insert("login_history", null, values);
    }

    // 5. Ambil Data History Login untuk Dashboard
    public ArrayList<String> getLoginHistory() {
        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT username, email, login_time FROM login_history ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                String record = "User: " + cursor.getString(0) + "\nEmail: " + cursor.getString(1) + "\nWaktu: " + cursor.getString(2);
                list.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ================= FITUR TRANSAKSI (LAMA) =================
    // (Kode transaksi kamu tidak diubah, tetap aman)
    public boolean tambahTransaksi(String tipe, double jumlah, String keterangan, String tanggal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("tipe", tipe);
        values.put("jumlah", jumlah);
        values.put("keterangan", keterangan);
        values.put("tanggal", tanggal);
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
                list.add(new TransaksiModel(cursor.getString(1), cursor.getDouble(2), cursor.getString(3), cursor.getString(4)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getMaxTransactionId() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MAX(id) FROM transaksi", null);
        int maxId = 0;
        if (cursor.moveToFirst()) {
            maxId = cursor.getInt(0);
        }
        cursor.close();
        return maxId;
    }

    public ArrayList<TransaksiModel> getDashboardTransaksi(int clearedId) {
        ArrayList<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM transaksi WHERE id > " + clearedId + " ORDER BY id DESC LIMIT 5", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransaksiModel(cursor.getString(1), cursor.getDouble(2), cursor.getString(3), cursor.getString(4)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}