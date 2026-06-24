package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class GuruDashboard extends AppCompatActivity {

    // Declare the UI elements
    private CardView daftarSiswaButton, inputLaporanButton, riwayatLaporanButton, logoutButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView emailTextView, kelasTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guru_dashboard);

        // Initialize FirebaseAuth
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI elements
        daftarSiswaButton = findViewById(R.id.daftarSiswaButton);
        inputLaporanButton = findViewById(R.id.inputLaporanButton);
        riwayatLaporanButton = findViewById(R.id.riwayatLaporanButton);
        logoutButton = findViewById(R.id.logoutButton);
        emailTextView = findViewById(R.id.emailTextView);
        kelasTextView = findViewById(R.id.kelasTextView);

        // Display the current user's email and kelas
        displayCurrentUserKelas();

        // Set up click listeners for each CardView button
        daftarSiswaButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuruDashboard.this, DaftarSiswaActivity.class);
            startActivity(intent);
        });

        inputLaporanButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuruDashboard.this, InputLaporanActivity.class);
            startActivity(intent);
        });

        riwayatLaporanButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuruDashboard.this, RiwayatLaporanActivity.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            // Log out of FirebaseAuth
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(GuruDashboard.this, "Berhasil logout", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(GuruDashboard.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void displayCurrentUserKelas() {
        if (mAuth.getCurrentUser() != null) {
            String email = mAuth.getCurrentUser().getEmail(); // Ambil email pengguna yang sedang login

            // Log untuk mengecek email pengguna
            Log.d("GuruDashboard", "User Email: " + email);

            // Ambil data kelas pengguna dari Firestore, menggunakan email sebagai document ID
            db.collection("users").document(email).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document != null && document.exists()) {
                                // Ambil field 'kelas' dari dokumen pengguna
                                String kelas = document.getString("kelas");
                                if (kelas != null && !kelas.isEmpty()) {
                                    kelasTextView.setText("Wali Kelas = " + kelas);  // Tampilkan kelas
                                } else {
                                    kelasTextView.setText("Kelas tidak ditemukan");
                                }
                            } else {
                                // Jika dokumen tidak ditemukan
                                kelasTextView.setText("Dokumen tidak ditemukan");
                                Log.d("GuruDashboard", "Dokumen untuk email " + email + " tidak ditemukan.");
                            }
                        } else {
                            // Jika gagal mengambil data
                            Toast.makeText(GuruDashboard.this, "Gagal mengambil data kelas", Toast.LENGTH_SHORT).show();
                            Log.d("GuruDashboard", "Gagal mengambil data: " + task.getException());
                        }
                    });
        } else {
            kelasTextView.setText("Hai, Kelas Tidak Dikenal");
        }
    }

}
