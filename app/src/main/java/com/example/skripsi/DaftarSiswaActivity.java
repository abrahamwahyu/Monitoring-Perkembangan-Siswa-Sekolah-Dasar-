package com.example.skripsi;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class DaftarSiswaActivity extends AppCompatActivity {

    private static final String TAG = "DaftarSiswaActivity";
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private RecyclerView recyclerViewSiswa;
    private LinearLayout emptyState;
    private TextView kelasText, totalSiswaText;
    private ArrayList<String> siswaList;
    private DaftarSiswaAdapter siswaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_siswa);

        recyclerViewSiswa = findViewById(R.id.recyclerViewSiswa);
        emptyState = findViewById(R.id.emptyState);
        kelasText = findViewById(R.id.kelasText);
        totalSiswaText = findViewById(R.id.totalSiswaText);
        siswaList = new ArrayList<>();

        // Set RecyclerView
        recyclerViewSiswa.setLayoutManager(new LinearLayoutManager(this));
        siswaAdapter = new DaftarSiswaAdapter(this, siswaList);
        recyclerViewSiswa.setAdapter(siswaAdapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Ambil email pengguna yang sedang login
        String emailGuru = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : null;
        if (emailGuru == null) {
            Toast.makeText(this, "Email tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ambil data guru untuk mendapatkan kelas
        db.collection("users")
                .whereEqualTo("email", emailGuru)
                .whereEqualTo("role", "guru")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String kelasGuru = queryDocumentSnapshots.getDocuments().get(0).getString("kelas");
                        if (kelasGuru != null) {
                            kelasText.setText(kelasGuru); // Tampilkan kelas guru
                            loadSiswaByKelas(kelasGuru); // Ambil siswa berdasarkan kelas
                        } else {
                            emptyState.setVisibility(View.VISIBLE);
                            TextView emptyMessage = emptyState.findViewById(R.id.emptyStateText);
                            emptyMessage.setText("Kelas tidak ditemukan untuk guru ini.");
                        }
                    } else {
                        emptyState.setVisibility(View.VISIBLE);
                        TextView emptyMessage = emptyState.findViewById(R.id.emptyStateText);
                        emptyMessage.setText("Data guru tidak ditemukan.");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Gagal mengambil data guru.", e);
                    Toast.makeText(this, "Gagal mengambil data guru.", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadSiswaByKelas(String kelasGuru) {
        db.collection("users")
                .whereEqualTo("kelas", kelasGuru)  // Filter berdasarkan kelas guru
                .whereEqualTo("role", "orangtua")  // Filter hanya data dengan role "orangtua"
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    siswaList.clear(); // Bersihkan data lama
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (var document : queryDocumentSnapshots) {
                            String emailOrangtua = document.getString("email");
                            if (emailOrangtua != null) {
                                siswaList.add(emailOrangtua); // Tambahkan email orangtua ke daftar
                            }
                        }
                        totalSiswaText.setText("Total Siswa: " + siswaList.size());
                        emptyState.setVisibility(View.GONE); // Sembunyikan empty state
                    } else {
                        emptyState.setVisibility(View.VISIBLE); // Tampilkan empty state
                    }
                    siswaAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Gagal mengambil data siswa.", e);
                    Toast.makeText(DaftarSiswaActivity.this, "Gagal mengambil data siswa.", Toast.LENGTH_SHORT).show();
                });
    }
}
