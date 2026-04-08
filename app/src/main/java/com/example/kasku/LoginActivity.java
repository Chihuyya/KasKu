package com.example.kasku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button btnLogin = findViewById(R.id.btnLogin);
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);

        // Aksi ketika tombol login ditekan
        btnLogin.setOnClickListener(v -> {
            // Ambil teks yang diketik user
            String username = etUsername.getText().toString();
            String password = etPassword.getText().toString();

            // Cek apakah username = admin dan password = 12345
            if (username.equals("admin") && password.equals("12345")) {
                // Jika benar, masuk ke menu utama
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                // Jika salah, munculkan pesan error
                Toast.makeText(LoginActivity.this, "Username atau Password salah!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}