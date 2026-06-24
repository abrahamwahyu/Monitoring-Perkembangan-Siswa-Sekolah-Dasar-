package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class InputAdminActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private AutoCompleteTextView roleSpinner, kelasSpinner; // Use AutoCompleteTextView instead of Spinner
    private Button saveButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_admin);

        // Inisialisasi elemen UI
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        roleSpinner = findViewById(R.id.roleSpinner);  // AutoCompleteTextView for role
        kelasSpinner = findViewById(R.id.kelasSpinner);  // AutoCompleteTextView for kelas
        saveButton = findViewById(R.id.addUserButton);

        // Inisialisasi Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Mengisi AutoCompleteTextView dengan data role
        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(this,
                R.array.roles, android.R.layout.simple_dropdown_item_1line);
        roleSpinner.setAdapter(roleAdapter);

        // Mengisi AutoCompleteTextView dengan data kelas
        ArrayAdapter<CharSequence> kelasAdapter = ArrayAdapter.createFromResource(this,
                R.array.kelas, android.R.layout.simple_dropdown_item_1line);
        kelasSpinner.setAdapter(kelasAdapter);

        // Menambahkan fungsi untuk tombol simpan
        saveButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String role = roleSpinner.getText().toString().trim();  // Get text from AutoCompleteTextView
            String kelas = kelasSpinner.getText().toString().trim();  // Get text from AutoCompleteTextView

            if (validateInput(email, password, role, kelas)) {
                checkEmailAvailability(email, password, role, kelas);
            }
        });
    }

    // Validasi input untuk memastikan data yang dimasukkan valid
    private boolean validateInput(String email, String password, String role, String kelas) {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email tidak valid!", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (role.isEmpty()) {
            Toast.makeText(this, "Pilih role pengguna!", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (kelas.isEmpty() && !role.equals("admin")) {
            Toast.makeText(this, "Pilih kelas pengguna!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    // Fungsi untuk memeriksa ketersediaan email (apakah sudah terdaftar)
    private void checkEmailAvailability(String email, String password, String role, String kelas) {
        mAuth.fetchSignInMethodsForEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().getSignInMethods().isEmpty()) {
                            registerUser(email, password, role, kelas);
                        } else {
                            // Pesan jika email sudah terdaftar
                            Toast.makeText(this, "Email sudah terdaftar. Gunakan email lain atau login.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Menangani kesalahan saat memeriksa email
                        Toast.makeText(this, "Gagal memeriksa email: " + (task.getException() != null ? task.getException().getMessage() : "Tidak diketahui"), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Fungsi untuk mendaftarkan pengguna baru
    private void registerUser(String email, String password, String role, String kelas) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveUserToFirestore(email, password, role, kelas); // Simpan data pengguna ke Firestore dengan UID
                    } else {
                        Toast.makeText(this, "Gagal mendaftar pengguna: " + (task.getException() != null ? task.getException().getMessage() : "Tidak diketahui"), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Fungsi untuk menyimpan data pengguna ke Firestore
    private void saveUserToFirestore(String email, String password, String role, String kelas) {
        // Data pengguna yang akan disimpan di Firestore
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("password", password);
        user.put("role", role);
        user.put("kelas", role.equals("admin") ? "0" : kelas); // Admin diberi kelas "0"

        // Menggunakan email sebagai ID dokumen di Firestore
        db.collection("users").document(email)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pengguna berhasil disimpan.", Toast.LENGTH_SHORT).show();
                    navigateToViewAdminActivity();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal menyimpan pengguna: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Fungsi untuk berpindah ke ViewAdminActivity setelah berhasil menyimpan pengguna
    private void navigateToViewAdminActivity() {
        Intent intent = new Intent(InputAdminActivity.this, ViewAdminActivity.class);
        startActivity(intent);
        finish();
    }
}
