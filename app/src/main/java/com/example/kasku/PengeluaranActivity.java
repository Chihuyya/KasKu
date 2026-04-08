package com.example.kasku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PengeluaranActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengeluaran);

        EditText etAmount = findViewById(R.id.etAmount);
        EditText etNote = findViewById(R.id.etNote);
        Button btnSimpan = findViewById(R.id.btnSimpan);

        DatabaseHelper db = new DatabaseHelper(this);

        btnSimpan.setOnClickListener(v -> {
            String strAmount = etAmount.getText().toString();
            String note = etNote.getText().toString();

            if (strAmount.isEmpty() || note.isEmpty()) {
                Toast.makeText(this, "Isi jumlah dan keterangan dulu!", Toast.LENGTH_SHORT).show();
            } else {
                double amount = Double.parseDouble(strAmount);

                // Simpan ke database dengan tipe "Pengeluaran"
                boolean isInserted = db.tambahTransaksi("Pengeluaran", amount, note);

                if (isInserted) {
                    Toast.makeText(this, "Pengeluaran berhasil dicatat!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}