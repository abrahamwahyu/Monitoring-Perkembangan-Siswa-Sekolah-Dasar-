package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.Map;

public class EditAdminActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private AutoCompleteTextView roleSpinner;
    private AutoCompleteTextView kelasSpinner;
    private MaterialButton updateButton;
    private MaterialButton cancelButton;  // Menambahkan tombol batal
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_admin);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();  // Menginisialisasi FirebaseAuth
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText); // Menghubungkan EditText untuk password
        roleSpinner = findViewById(R.id.roleSpinner);
        kelasSpinner = findViewById(R.id.kelasSpinner); // Menghubungkan Spinner untuk kelas
        updateButton = findViewById(R.id.updateButton);
        cancelButton = findViewById(R.id.cancelButton);  // Menghubungkan tombol batal

        // Ambil data dari Intent
        String userEmail = getIntent().getStringExtra("user_email");
        String userRole = getIntent().getStringExtra("user_role");
        String userKelas = getIntent().getStringExtra("user_kelas"); // Menambahkan data kelas

        emailEditText.setText(userEmail);  // Set email yang tidak bisa diedit

        // Set adapter untuk roleSpinner (AutoCompleteTextView)
        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(this, R.array.roles, android.R.layout.simple_dropdown_item_1line);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(roleAdapter);

        // Pastikan userRole ada di dalam array, dan atur posisi spinner
        int rolePosition = roleAdapter.getPosition(userRole);
        if (rolePosition != -1) {
            roleSpinner.setText(roleAdapter.getItem(rolePosition), false); // Set nilai yang sudah ada
        } else {
            // Handle case if role not found
            Toast.makeText(this, "Role tidak ditemukan", Toast.LENGTH_SHORT).show();
        }

        // Set adapter untuk kelasSpinner (AutoCompleteTextView)
        ArrayAdapter<CharSequence> kelasAdapter = ArrayAdapter.createFromResource(this, R.array.kelas, android.R.layout.simple_dropdown_item_1line);
        kelasAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        kelasSpinner.setAdapter(kelasAdapter);

        // Pastikan userKelas ada di dalam array, dan atur posisi spinner
        int kelasPosition = kelasAdapter.getPosition(userKelas);
        if (kelasPosition != -1) {
            kelasSpinner.setText(kelasAdapter.getItem(kelasPosition), false); // Set nilai yang sudah ada
        } else {
            // Handle case if kelas not found
            Toast.makeText(this, "Kelas tidak ditemukan", Toast.LENGTH_SHORT).show();
        }

        updateButton.setOnClickListener(v -> {
            String updatedRole = roleSpinner.getText().toString();  // Ambil role yang dipilih
            String updatedPassword = passwordEditText.getText().toString(); // Ambil password baru
            String updatedKelas = kelasSpinner.getText().toString(); // Ambil kelas baru
            updateUser(userEmail, updatedRole, updatedPassword, updatedKelas);
        });

        // Menambahkan aksi untuk tombol batal
        cancelButton.setOnClickListener(v -> {
            // Pindah ke ViewAdminActivity tanpa melakukan perubahan
            Intent intent = new Intent(EditAdminActivity.this, ViewAdminActivity.class);
            startActivity(intent);
            finish(); // Menutup EditAdminActivity
        });
    }

    private void updateUser(String email, String role, String password, String kelas) {
        // Membuat map untuk data yang akan diperbarui
        Map<String, Object> updates = new HashMap<>();
        updates.put("role", role);
        updates.put("kelas", kelas); // Menambahkan kelas ke dalam data yang diperbarui

        // Perbarui password jika ada input dan password tidak kosong
        if (!password.isEmpty()) {
            updates.put("password", password);  // Perbarui password jika ada input
            updatePasswordInAuth(email, password);  // Update password di Firebase Authentication
        }

        db.collection("users").document(email)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditAdminActivity.this, "Data berhasil diperbarui.", Toast.LENGTH_SHORT).show();
                    // Kembali ke ViewAdminActivity dan refresh data
                    Intent intent = new Intent(EditAdminActivity.this, ViewAdminActivity.class);
                    startActivity(intent);
                    finish(); // Menutup EditAdminActivity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditAdminActivity.this, "Gagal memperbarui data.", Toast.LENGTH_SHORT).show();
                });
    }

    // Fungsi untuk memperbarui password di Firebase Authentication
    private void updatePasswordInAuth(String email, String password) {
        mAuth.getCurrentUser().updatePassword(password)
                .addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        Toast.makeText(EditAdminActivity.this, "Password berhasil diperbarui.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(EditAdminActivity.this, "Gagal memperbarui password.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
