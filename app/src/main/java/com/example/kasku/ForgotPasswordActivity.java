package com.example.kasku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etResetEmail;
    Button btnResetPassword;
    TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Nah, ini sekarang sudah pakai layout sendiri!
        setContentView(R.layout.activity_forgot_password);

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Aksi saat tombol reset dipencet
        btnResetPassword.setOnClickListener(v -> {
            String email = etResetEmail.getText().toString();

            if (email.isEmpty()) {
                Toast.makeText(this, "Masukkan email terlebih dahulu!", Toast.LENGTH_SHORT).show();
            } else {
                // Karena kita belum ada server sungguhan untuk kirim email,
                // ini kita buat simulasi berhasil saja
                Toast.makeText(this, "Link reset password telah dikirim ke " + email, Toast.LENGTH_LONG).show();
                finish(); // Tutup halaman ini dan otomatis kembali ke Login
            }
        });

        // Aksi saat teks 'Kembali ke Login' dipencet
        tvBackToLogin.setOnClickListener(v -> {
            finish(); // Tutup halaman ini dan kembali ke Login
        });
    }
}