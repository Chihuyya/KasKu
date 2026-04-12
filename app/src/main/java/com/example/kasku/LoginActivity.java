package com.example.kasku;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Import Volley
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    EditText etUsername, etPassword;
    Button btn_login;
    ImageView iconIg, iconGithub, iconDiscord;
    TextView tvSignUp, tvForgotPassword;
    DatabaseHelper db; // Tetap dipertahankan untuk nyatet riwayat login lokal

    // URL API Login (Sama seperti register, sesuaikan IP jika pakai HP fisik)
    private static final String URL_LOGIN = "http://10.0.2.2/kasku/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btn_login = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        iconIg = findViewById(R.id.iconIg);
        iconGithub = findViewById(R.id.iconGithub);
        iconDiscord = findViewById(R.id.iconDiscord);

        // --- AKSI TOMBOL LOGIN (Sekarang pakai Volley ke MySQL) ---
        btn_login.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Isi Username & Password!", Toast.LENGTH_SHORT).show();
            } else {
                loginKeServer(user, pass);
            }
        });

        // --- PINDAH KE SIGN UP ---
        tvSignUp.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        // --- PINDAH KE FORGOT PASSWORD ---
        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        // Aksi Sosmed...
        iconIg.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/khaisqnn/?hl=id"))));
        iconGithub.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Chihuyya"))));
        iconDiscord.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.com/users/375995198808784899"))));
    }

    // --- FUNGSI LOGIN KE XAMPP ---
    private void loginKeServer(final String username, final String password) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_LOGIN,
                response -> {
                    // Cek balasan dari PHP
                    if (response.contains("sukses")) {
                        // Pecah respon untuk ambil email (karena formatnya "sukses|email@gmail.com")
                        String[] data = response.split("\\|");
                        String email = data[1];

                        // Catat ke SQLite untuk halaman Riwayat Login kamu yang udah estetik
                        db.recordLogin(username, email);

                        Toast.makeText(LoginActivity.this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                        // Pindah ke MainActivity
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("USER_NAME", username);
                        startActivity(intent);
                        finish();
                    } else if (response.contains("gagal")) {
                        Toast.makeText(LoginActivity.this, "Username atau Password Salah!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "Respon server tidak dikenali: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Toast.makeText(LoginActivity.this, "Error Koneksi: " + error.toString(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}