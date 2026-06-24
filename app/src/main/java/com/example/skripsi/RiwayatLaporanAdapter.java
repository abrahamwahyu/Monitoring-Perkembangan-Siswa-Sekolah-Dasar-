package com.example.skripsi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class RiwayatLaporanAdapter extends RecyclerView.Adapter<RiwayatLaporanAdapter.ViewHolder> {

    private ArrayList<Laporan> riwayatList;

    public RiwayatLaporanAdapter(ArrayList<Laporan> riwayatList) {
        this.riwayatList = riwayatList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_riwayat_laporan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the current Laporan item
        Laporan laporan = riwayatList.get(position);

        // Set email and tanggal
        holder.textViewEmail.setText(laporan.getEmail());
        holder.textViewTanggal.setText(laporan.getTanggal());

        // Set nilai akademik badge
        holder.textViewAkademik.setText(laporan.getAkademik());

        // Set karakter and kegiatan descriptions
        holder.textViewKarakter.setText(laporan.getKarakter());
        holder.textViewKegiatan.setText(laporan.getKegiatan());
    }

    @Override
    public int getItemCount() {
        return riwayatList.size();
    }

    // New method to update the data in the adapter
    public void updateList(ArrayList<Laporan> newList) {
        riwayatList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewEmail, textViewTanggal, textViewAkademik, textViewKarakter, textViewKegiatan;
        MaterialCardView cardAkademik;  // Card for Akademik section (optional)

        public ViewHolder(View itemView) {
            super(itemView);

            // Bind views to the ViewHolder
            textViewEmail = itemView.findViewById(R.id.textViewEmail);
            textViewTanggal = itemView.findViewById(R.id.textViewTanggal);
            textViewAkademik = itemView.findViewById(R.id.textViewAkademik);
            textViewKarakter = itemView.findViewById(R.id.textViewKarakter);
            textViewKegiatan = itemView.findViewById(R.id.textViewKegiatan);
        }
    }
}
