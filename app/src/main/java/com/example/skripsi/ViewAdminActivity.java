package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class ViewAdminActivity extends AppCompatActivity {

    private static final String TAG = "ViewAdminActivity";
    private RecyclerView adminRecyclerView;  // Ganti dari ListView ke RecyclerView
    private FirebaseFirestore db;
    private ArrayList<User> adminList;
    private UserAdapter adapter;
    private MaterialToolbar toolbar;
    private EditText searchEditText;  // Menambahkan EditText untuk pencarian

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_admin);

        // Inisialisasi Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);  // Set the toolbar as the action bar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // Enable the back button

        db = FirebaseFirestore.getInstance();
        adminRecyclerView = findViewById(R.id.adminRecyclerView);  // Ganti dengan ID RecyclerView yang benar
        searchEditText = findViewById(R.id.searchEditText);  // Inisialisasi EditText untuk pencarian

        adminList = new ArrayList<>();
        adapter = new UserAdapter(this, adminList);
        adminRecyclerView.setLayoutManager(new LinearLayoutManager(this));  // Set LayoutManager untuk RecyclerView
        adminRecyclerView.setAdapter(adapter);

        // Menambahkan TextWatcher untuk pencarian
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                filterUsers(charSequence.toString());  // Panggil filterUsers setiap kali teks berubah
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        // Memastikan hanya pengguna yang terautentikasi yang dapat melihat data
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            fetchAllUserData();  // Ambil semua data pengguna
        } else {
            Toast.makeText(ViewAdminActivity.this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
        }
    }

    // Fungsi untuk mengambil semua data pengguna dari Firestore
    private void fetchAllUserData() {
        db.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    adminList.clear(); // Bersihkan data lama
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String email = document.getString("email");
                        String role = document.getString("role");
                        String kelas = document.getString("kelas");
                        adminList.add(new User(email, role, kelas)); // Tambahkan data terbaru ke list
                    }
                    adapter.notifyDataSetChanged(); // Menyegarkan tampilan RecyclerView
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ViewAdminActivity.this, "Gagal mengambil data.", Toast.LENGTH_SHORT).show();
                });
    }

    // Fungsi untuk menghapus user dari Firestore
    public void deleteUserFromFirestore(String email) {
        // Hapus pengguna dari Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(email)  // Gunakan email sebagai ID dokumen
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // Berhasil menghapus data dari Firestore, sekarang perbarui tampilan
                    fetchAllUserData(); // Memperbarui data di RecyclerView

                    // Tampilkan pop-up berhasil
                    Toast.makeText(ViewAdminActivity.this, "Data pengguna berhasil dihapus.", Toast.LENGTH_SHORT).show();

                    // Hapus pengguna dari Firebase Authentication setelah berhasil dihapus dari Firestore
                    FirebaseAuth mAuth = FirebaseAuth.getInstance();
                    FirebaseUser user = mAuth.getCurrentUser();

                    if (user != null && user.getEmail().equals(email)) {
                        user.delete()
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        // Berhasil menghapus akun pengguna
                                        Toast.makeText(ViewAdminActivity.this, "Akun pengguna berhasil dihapus.", Toast.LENGTH_SHORT).show();
                                    } else {
                                        // Gagal menghapus akun pengguna
                                        Toast.makeText(ViewAdminActivity.this, "Gagal menghapus akun pengguna: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    // Menangani kegagalan saat menghapus data dari Firestore
                    Toast.makeText(ViewAdminActivity.this, "Gagal menghapus data pengguna: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Fungsi untuk menyaring data pengguna berdasarkan pencarian
    private void filterUsers(String query) {
        ArrayList<User> filteredList = new ArrayList<>();
        for (User user : adminList) {
            if (user.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                    user.getRole().toLowerCase().contains(query.toLowerCase()) ||
                    user.getKelas().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(user);  // Menambahkan pengguna yang cocok dengan query
            }
        }

        // Memperbarui data yang ditampilkan di RecyclerView
        adapter.updateList(filteredList);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Memastikan hanya pengguna yang terautentikasi yang dapat mengambil data pada saat activity dimulai
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            fetchAllUserData();  // Ambil semua data pengguna
        } else {
            Toast.makeText(ViewAdminActivity.this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Ketika tombol kembali ditekan, kembali ke Activity_Admin_Dashboard
        Intent intent = new Intent(ViewAdminActivity.this, AdminDashboard.class);
        startActivity(intent);
        finish();  // Menutup ViewAdminActivity
        return true;
    }
}
