package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboard extends AppCompatActivity {

    private Button InputDataButton, viewDataButton, LogOutButton;
    private FirebaseAuth mAuth;
    private TextView emailTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Inisialisasi FirebaseAuth
        mAuth = FirebaseAuth.getInstance();

        // Inisialisasi elemen UI
        InputDataButton = findViewById(R.id.inputDataButton);
        viewDataButton = findViewById(R.id.viewDataButton);
        LogOutButton = findViewById(R.id.LogOutButton);
        emailTextView = findViewById(R.id.emailTextView);  // TextView untuk menampilkan email pengguna

        // Tampilkan email pengguna yang login
        displayCurrentUserEmail();

        // Tombol untuk mengelola pengguna (Input Admin)
        InputDataButton.setOnClickListener(v -> {
            // Arahkan ke aktivitas pengelolaan pengguna
            startActivity(new Intent(AdminDashboard.this, InputAdminActivity.class));
        });

        // Tombol untuk melihat data (view data pengguna)
        viewDataButton.setOnClickListener(v -> {
            // Arahkan ke aktivitas untuk melihat laporan atau data pengguna
            startActivity(new Intent(AdminDashboard.this, ViewAdminActivity.class));
        });

        // Tombol untuk logout
        LogOutButton.setOnClickListener(v -> {
            // Logout dari Firebase Auth
            mAuth.signOut();
            Toast.makeText(AdminDashboard.this, "Berhasil Logout", Toast.LENGTH_SHORT).show();

            // Arahkan ke login screen
            Intent intent = new Intent(AdminDashboard.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Tutup aktivitas AdminDashboard agar tidak bisa kembali ke halaman ini
        });
    }

    private void displayCurrentUserEmail() {
        // Mendapatkan pengguna yang sedang login
        if (mAuth.getCurrentUser() != null) {
            String email = mAuth.getCurrentUser().getEmail();  // Ambil email pengguna
            emailTextView.setText("Hai, " + email);  // Tampilkan email di TextView
        } else {
            emailTextView.setText("Hai, Pengguna Tidak Dikenal");  // Jika tidak ada user login
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Mengecek apakah ada user yang sudah login
        if (mAuth.getCurrentUser() == null) {
            // Jika tidak ada user yang login, arahkan ke halaman login
            Intent intent = new Intent(AdminDashboard.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Tutup AdminDashboard agar tidak bisa kembali
        }
    }
}
