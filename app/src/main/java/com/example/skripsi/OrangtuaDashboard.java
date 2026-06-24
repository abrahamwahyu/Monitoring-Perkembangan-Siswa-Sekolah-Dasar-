package com.example.skripsi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrangtuaDashboard extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private RecyclerView recyclerViewLaporan;
    private LaporanAdapter laporanAdapter;
    private ArrayList<Laporan> laporanList;
    private LineChart lineChart;
    private Button logoutButton;
    private TextView welcomeText, emailTextView, kelasTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orangtua_dashboard);

        // Initialize Firebase and Views
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        recyclerViewLaporan = findViewById(R.id.recyclerViewLaporan);
        lineChart = findViewById(R.id.lineChart);
        logoutButton = findViewById(R.id.logoutButton);

        welcomeText = findViewById(R.id.welcomeText);
        emailTextView = findViewById(R.id.emailTextView);
        kelasTextView = findViewById(R.id.kelasTextView);

        // Set up RecyclerView
        recyclerViewLaporan.setLayoutManager(new LinearLayoutManager(this));
        laporanList = new ArrayList<>();
        laporanAdapter = new LaporanAdapter(laporanList);
        recyclerViewLaporan.setAdapter(laporanAdapter);

        // Set Logout Button Action
        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();  // Logout from Firebase Auth
            Toast.makeText(OrangtuaDashboard.this, "Berhasil logout", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(OrangtuaDashboard.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK); // Clear the activity stack
            startActivity(intent);
            finish(); // Close the current activity
        });

        // Load User Data
        loadUserData();

        // Load Laporan
        String email = auth.getCurrentUser().getEmail();
        if (email == null) {
            Toast.makeText(this, "Email tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show();
            return;
        }

        loadLaporan(email);
    }

    private void loadUserData() {
        String email = auth.getCurrentUser().getEmail();
        if (email != null) {
            // Set the welcome message and user details
            welcomeText.setText("Selamat datang,");
            emailTextView.setText("Orang Tua dari " + email);

            // Fetch user data (kelas)
            db.collection("users")  // Assuming the collection is called "users"
                    .document(email)  // Use the email as the document ID
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Get the class information from the document
                            String kelas = documentSnapshot.getString("kelas");  // Assuming the class is stored in the "kelas" field
                            kelasTextView.setText("Kelas: " + (kelas != null ? kelas : "Tidak ada kelas tersedia"));
                        } else {
                            kelasTextView.setText("Kelas: Tidak ditemukan");
                        }
                    })
                    .addOnFailureListener(e -> {
                        kelasTextView.setText("Kelas: Gagal mengambil data");
                    });
        }
    }

    private void loadLaporan(String email) {
        db.collection("laporan")
                .document(email)
                .collection("tanggal")
                .orderBy("tanggal")  // Mengurutkan berdasarkan tanggal
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Entry> chartEntries = new ArrayList<>();
                    List<String> tanggalList = new ArrayList<>();
                    int index = 0;

                    // Clear previous data before adding new data to prevent duplicates
                    laporanList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        String tanggal = document.getId();
                        String akademik = document.getString("akademik");
                        String karakter = document.getString("karakter");
                        String kegiatan = document.getString("kegiatan");

                        // Menambahkan laporan ke daftar laporan
                        laporanList.add(new Laporan(email, tanggal, akademik, karakter, kegiatan));

                        // Menambahkan data untuk grafik
                        try {
                            if (akademik != null && !akademik.isEmpty()) {
                                float nilaiAkademik = Float.parseFloat(akademik);
                                chartEntries.add(new Entry(index++, nilaiAkademik)); // Menambahkan nilai akademik ke grafik
                                tanggalList.add(tanggal); // Menyimpan tanggal untuk label X-Axis
                            }
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Gagal memproses nilai akademik untuk tanggal: " + tanggal, Toast.LENGTH_SHORT).show();
                        }
                    }

                    // Update RecyclerView
                    laporanAdapter.notifyDataSetChanged();

                    // Update grafik
                    setupLineChart(chartEntries, tanggalList);

                    // Handle empty state
                    if (laporanList.isEmpty()) {
                        findViewById(R.id.emptyState).setVisibility(View.VISIBLE);
                        recyclerViewLaporan.setVisibility(View.GONE);
                    } else {
                        findViewById(R.id.emptyState).setVisibility(View.GONE);
                        recyclerViewLaporan.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengambil laporan.", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupLineChart(List<Entry> chartEntries, List<String> tanggalList) {
        if (chartEntries.isEmpty()) {
            Toast.makeText(this, "Tidak ada data untuk grafik.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Setup dataset untuk grafik
        LineDataSet dataSet = new LineDataSet(chartEntries, "Rata-rata Akademik");
        dataSet.setColor(ContextCompat.getColor(this, R.color.colorPrimary));
        dataSet.setValueTextColor(ContextCompat.getColor(this, android.R.color.black));
        dataSet.setLineWidth(2f);

        // Membuat data untuk grafik
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        // Setup X-Axis dengan tanggal sebagai label
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f); // Set granularity for X-Axis

        // Menambahkan tanggal sebagai label di sumbu X
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value, AxisBase axis) {
                int index = (int) value;  // Cast value to int
                if (index >= 0 && index < tanggalList.size()) {
                    return tanggalList.get(index);  // Menggunakan tanggal sebagai label
                }
                return "";
            }
        });

        // Setup Y-Axis
        YAxis leftAxis = lineChart.getAxisLeft();
        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setEnabled(false); // Menonaktifkan sumbu Y kanan

        // Menyesuaikan batas Y-Axis
        leftAxis.setAxisMinimum(0f); // Nilai minimum untuk Y-Axis
        leftAxis.setAxisMaximum(100f); // Nilai maksimum untuk Y-Axis (untuk nilai akademik)

        lineChart.getDescription().setEnabled(false); // Menonaktifkan deskripsi grafik
        lineChart.invalidate(); // Refresh grafik
    }

}
