package com.example.kasku;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class PemasukanActivity extends AppCompatActivity {

    String currentUsername;
    private static final String URL_TAMBAH = "http://10.0.2.2/kasku/tambah_transaksi.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pemasukan);

        // Ambil "KTP" (username) dari dompet SharedPreferences
        SharedPreferences sharedPref = getSharedPreferences("KasKuPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPref.getString("current_user", "");

        // Mengenali kolom inputan dari desain XML
        EditText etAmount = findViewById(R.id.etAmount);
        EditText etNote = findViewById(R.id.etNote);
        Button btnSimpan = findViewById(R.id.btnSimpan);

        btnSimpan.setOnClickListener(v -> {
            String strAmount = etAmount.getText().toString().trim();
            String note = etNote.getText().toString().trim();

            if (strAmount.isEmpty() || note.isEmpty()) {
                Toast.makeText(this, "Isi jumlah dan keterangan dulu!", Toast.LENGTH_SHORT).show();
            } else if (currentUsername.isEmpty()) {
                Toast.makeText(this, "Error: Sesi login tidak terdeteksi!", Toast.LENGTH_SHORT).show();
            } else {
                // Tipe dikunci pakai huruf kecil "pemasukan" agar cocok dengan ENUM di database
                simpanKeServer(currentUsername, "pemasukan", strAmount, note);
            }
        });
    }

    private void simpanKeServer(final String username, final String tipe, final String jumlah, final String keterangan) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_TAMBAH,
                response -> {
                    Toast.makeText(PemasukanActivity.this, response, Toast.LENGTH_LONG).show();
                    if (response.contains("Berhasil")) {
                        finish(); // Kembali ke halaman sebelumnya jika sukses
                    }
                },
                error -> {
                    Toast.makeText(PemasukanActivity.this, "Error Koneksi: " + error.toString(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("tipe", tipe);
                params.put("jumlah", jumlah);
                params.put("keterangan", keterangan);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}