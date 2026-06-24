package com.example.skripsi;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class InputLaporanActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private AutoCompleteTextView spinnerOrangTua;
    private TextView textViewTanggal;
    private EditText editTextAkademik, editTextKarakter, editTextKegiatan;
    private Button btnSubmitLaporan;
    private ArrayList<String> orangTuaEmails;
    private String kelasGuru;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_laporan);

        // Inisialisasi komponen UI
        spinnerOrangTua = findViewById(R.id.spinnerOrangTua);
        textViewTanggal = findViewById(R.id.textViewTanggal);
        editTextAkademik = findViewById(R.id.editTextAkademik);
        editTextKarakter = findViewById(R.id.editTextKarakter);
        editTextKegiatan = findViewById(R.id.editTextKegiatan);
        btnSubmitLaporan = findViewById(R.id.btnSubmitLaporan);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        orangTuaEmails = new ArrayList<>();

        // Ambil data kelas guru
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
                        kelasGuru = queryDocumentSnapshots.getDocuments().get(0).getString("kelas");
                        loadOrangTuaEmails(kelasGuru);
                    } else {
                        Toast.makeText(this, "Data guru tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengambil data guru.", Toast.LENGTH_SHORT).show();
                });

        String tanggal = getCurrentDate();
        textViewTanggal.setText(tanggal);

        // Set listener untuk memungkinkan pengguna memilih tanggal
        textViewTanggal.setOnClickListener(v -> {
            showDatePickerDialog();
        });

        btnSubmitLaporan.setOnClickListener(v -> {
            String selectedEmail = spinnerOrangTua.getText().toString(); // Ambil email orang tua dari AutoCompleteTextView
            String tanggalLaporan = textViewTanggal.getText().toString();
            String akademik = editTextAkademik.getText().toString();
            String karakter = editTextKarakter.getText().toString();
            String kegiatan = editTextKegiatan.getText().toString();

            if (TextUtils.isEmpty(selectedEmail) || TextUtils.isEmpty(tanggalLaporan) ||
                    TextUtils.isEmpty(akademik) || TextUtils.isEmpty(karakter) || TextUtils.isEmpty(kegiatan)) {
                Toast.makeText(this, "Mohon lengkapi data.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSubmitLaporan.setEnabled(false);

            db.collection("laporan")
                    .document(selectedEmail)
                    .collection("tanggal")
                    .document(tanggalLaporan)
                    .set(new Laporan(selectedEmail, tanggalLaporan, akademik, karakter, kegiatan))
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Laporan berhasil disimpan.", Toast.LENGTH_SHORT).show();
                        // Pindah ke RiwayatLaporanActivity setelah input berhasil
                        Intent intent = new Intent(InputLaporanActivity.this, RiwayatLaporanActivity.class);
                        startActivity(intent);
                        finish(); // Mengakhiri activity ini
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gagal menyimpan laporan.", Toast.LENGTH_SHORT).show();
                        btnSubmitLaporan.setEnabled(true);
                    });
        });
    }

    private void loadOrangTuaEmails(String kelasGuru) {
        db.collection("users")
                .whereEqualTo("kelas", kelasGuru)
                .whereEqualTo("role", "orangtua")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    orangTuaEmails.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        orangTuaEmails.add(document.getString("email"));
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, orangTuaEmails);
                    spinnerOrangTua.setAdapter(adapter); // Set adapter for AutoCompleteTextView
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengambil data orangtua.", Toast.LENGTH_SHORT).show();
                });
    }

    private String getCurrentDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", getResources().getConfiguration().locale);
        return sdf.format(calendar.getTime());
    }

    // Menampilkan DatePickerDialog
    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this, (view, year, month, dayOfMonth) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", getResources().getConfiguration().locale);
            textViewTanggal.setText(sdf.format(selectedDate.getTime()));
        },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
}
