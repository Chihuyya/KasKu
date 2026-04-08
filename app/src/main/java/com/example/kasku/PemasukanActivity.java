package com.example.kasku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PemasukanActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pemasukan);

        // Mengenali kolom inputan dari desain XML
        EditText etAmount = findViewById(R.id.etAmount);
        EditText etNote = findViewById(R.id.etNote);
        Button btnSimpan = findViewById(R.id.btnSimpan);

        // Memanggil buku catatan (database) kita
        DatabaseHelper db = new DatabaseHelper(this);

        btnSimpan.setOnClickListener(v -> {
            String strAmount = etAmount.getText().toString();
            String note = etNote.getText().toString();

            // Cek apakah ada yang masih kosong
            if (strAmount.isEmpty() || note.isEmpty()) {
                Toast.makeText(this, "Isi jumlah dan keterangan dulu!", Toast.LENGTH_SHORT).show();
            } else {
                // Ubah teks menjadi angka desimal (double)
                double amount = Double.parseDouble(strAmount);

                // Simpan ke database dengan tipe "Pemasukan"
                boolean isInserted = db.tambahTransaksi("Pemasukan", amount, note);

                if (isInserted) {
                    Toast.makeText(this, "Pemasukan berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    finish(); // Kembali ke halaman sebelumnya
                } else {
                    Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}