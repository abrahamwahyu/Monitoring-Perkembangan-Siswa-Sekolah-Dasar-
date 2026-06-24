package com.example.skripsi;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class RiwayatLaporanActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private RecyclerView recyclerViewRiwayat;
    private RiwayatLaporanAdapter riwayatLaporanAdapter;
    private ArrayList<Laporan> riwayatList;
    private AutoCompleteTextView filterSiswa;
    private ProgressBar loadingProgress;
    private View emptyState;
    private ArrayList<String> emailList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat_laporan);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        recyclerViewRiwayat = findViewById(R.id.recyclerViewRiwayat);
        filterSiswa = findViewById(R.id.filterSiswa);
        loadingProgress = findViewById(R.id.loadingProgress);
        emptyState = findViewById(R.id.emptyState);

        recyclerViewRiwayat.setLayoutManager(new LinearLayoutManager(this));

        riwayatList = new ArrayList<>();
        riwayatLaporanAdapter = new RiwayatLaporanAdapter(riwayatList);
        recyclerViewRiwayat.setAdapter(riwayatLaporanAdapter);

        emailList = new ArrayList<>();

        String emailGuru = auth.getCurrentUser().getEmail();
        if (emailGuru == null) {
            Toast.makeText(this, "Email tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .whereEqualTo("email", emailGuru)
                .whereEqualTo("role", "guru")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String kelasGuru = queryDocumentSnapshots.getDocuments().get(0).getString("kelas");
                        loadRiwayatLaporan(kelasGuru);
                    } else {
                        Toast.makeText(this, "Data guru tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengambil data guru.", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadRiwayatLaporan(String kelasGuru) {
        showLoadingState(true);

        db.collection("users")
                .whereEqualTo("kelas", kelasGuru)
                .whereEqualTo("role", "orangtua")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        ArrayList<String> emailOrangTuaList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String emailOrangTua = document.getString("email");
                            emailOrangTuaList.add(emailOrangTua);

                            // Add email to the filter list if it's not already there
                            if (!emailList.contains(emailOrangTua)) {
                                emailList.add(emailOrangTua);
                            }
                        }

                        // Set up AutoCompleteTextView for filtering by student email
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, emailList);
                        filterSiswa.setAdapter(adapter);

                        filterSiswa.setOnItemClickListener((parent, view, position, id) -> {
                            String selectedEmail = emailList.get(position);
                            filterRiwayatByEmail(selectedEmail);
                        });

                        // Fetch reports for each parent email
                        for (String emailOrangTua : emailOrangTuaList) {
                            db.collection("laporan")
                                    .document(emailOrangTua)
                                    .collection("tanggal")
                                    .get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        if (!querySnapshot.isEmpty()) {
                                            for (QueryDocumentSnapshot laporanDocument : querySnapshot) {
                                                String tanggal = laporanDocument.getId();
                                                String akademik = laporanDocument.getString("akademik");
                                                String karakter = laporanDocument.getString("karakter");
                                                String kegiatan = laporanDocument.getString("kegiatan");

                                                // Using your Laporan class fields
                                                riwayatList.add(new Laporan(emailOrangTua, tanggal, akademik, karakter, kegiatan));
                                            }
                                        }
                                        riwayatLaporanAdapter.notifyDataSetChanged();
                                        showLoadingState(false);
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Gagal mengambil laporan.", Toast.LENGTH_SHORT).show();
                                        showLoadingState(false);
                                    });
                        }
                    } else {
                        Toast.makeText(this, "Tidak ada orangtua untuk kelas ini.", Toast.LENGTH_SHORT).show();
                        showLoadingState(false);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengambil data orang tua.", Toast.LENGTH_SHORT).show();
                    showLoadingState(false);
                });
    }

    private void filterRiwayatByEmail(String selectedEmail) {
        ArrayList<Laporan> filteredList = new ArrayList<>();
        for (Laporan laporan : riwayatList) {
            if (laporan.getEmail().equals(selectedEmail)) {
                filteredList.add(laporan);
            }
        }
        riwayatLaporanAdapter.updateList(filteredList);
    }

    private void showLoadingState(boolean isLoading) {
        loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    private void showEmptyState(boolean isEmpty) {
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerViewRiwayat.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
