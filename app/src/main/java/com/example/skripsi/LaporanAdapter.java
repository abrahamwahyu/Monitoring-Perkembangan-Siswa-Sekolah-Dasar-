package com.example.skripsi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LaporanAdapter extends RecyclerView.Adapter<LaporanAdapter.LaporanViewHolder> {

    private final List<Laporan> laporanList;

    public LaporanAdapter(List<Laporan> laporanList) {
        this.laporanList = laporanList;
    }

    @NonNull
    @Override
    public LaporanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_laporan, parent, false);
        return new LaporanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LaporanViewHolder holder, int position) {
        Laporan laporan = laporanList.get(position);
        holder.textTanggal.setText(laporan.getTanggal());
        holder.textAkademik.setText("Akademik: " + laporan.getAkademik());
        holder.textKarakter.setText("Karakter: " + laporan.getKarakter());
        holder.textKegiatan.setText("Kegiatan: " + laporan.getKegiatan());
    }

    @Override
    public int getItemCount() {
        return laporanList.size();
    }

    public static class LaporanViewHolder extends RecyclerView.ViewHolder {
        private final TextView textTanggal;
        private final TextView textAkademik;
        private final TextView textKarakter;
        private final TextView textKegiatan;

        public LaporanViewHolder(@NonNull View itemView) {
            super(itemView);
            textTanggal = itemView.findViewById(R.id.textTanggal);
            textAkademik = itemView.findViewById(R.id.textAkademik);
            textKarakter = itemView.findViewById(R.id.textKarakter);
            textKegiatan = itemView.findViewById(R.id.textKegiatan);
        }
    }
}
