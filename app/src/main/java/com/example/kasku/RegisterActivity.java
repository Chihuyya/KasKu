package com.example.kasku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Import tambahan untuk Volley (Internet)
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    EditText regUser, regEmail, regPhone, regPass, regConfirmPass;
    Button btnRegister;

    // PENTING: Ganti 10.0.2.2 dengan IP WiFi laptopmu JIKA kamu ngetesnya pakai HP Fisik yang dicolok kabel!
    // Kalau pakai Emulator bawaan Android Studio, biarkan saja 10.0.2.2
    private static final String URL_REGISTER = "http://10.0.2.2/kasku/register.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        regUser = findViewById(R.id.regUser);
        regEmail = findViewById(R.id.regEmail);
        regPhone = findViewById(R.id.regPhone);
        regPass = findViewById(R.id.regPass);
        regConfirmPass = findViewById(R.id.regConfirmPass);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String user = regUser.getText().toString().trim();
            String email = regEmail.getText().toString().trim();
            String phone = regPhone.getText().toString().trim();
            String pass = regPass.getText().toString().trim();
            String confPass = regConfirmPass.getText().toString().trim();

            if(user.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
            } else if (!pass.equals(confPass)) {
                Toast.makeText(this, "Password tidak cocok!", Toast.LENGTH_SHORT).show();
            } else {
                // Eksekusi fungsi register ke MySQL melalui PHP
                registerToMySQL(user, email, phone, pass);
            }
        });
    }

    private void registerToMySQL(final String username, final String email, final String phone, final String password) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_REGISTER,
                response -> {
                    // Respon dari file register.php (yang ada perintah echo) akan ditangkap di sini
                    Toast.makeText(RegisterActivity.this, response, Toast.LENGTH_LONG).show();

                    if(response.contains("Registrasi Berhasil")){
                        finish(); // Kembali ke halaman login jika sukses
                    }
                },
                error -> {
                    // Jika XAMPP mati atau IP salah, masuknya ke sini
                    Toast.makeText(RegisterActivity.this, "Error Koneksi: " + error.toString(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                // Menyusun data yang akan dikirim ke script PHP
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("email", email);
                params.put("phone", phone);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}