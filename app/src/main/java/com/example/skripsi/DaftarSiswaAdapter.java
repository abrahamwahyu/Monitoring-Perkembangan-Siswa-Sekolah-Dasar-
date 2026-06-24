package com.example.skripsi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class DaftarSiswaAdapter extends RecyclerView.Adapter<DaftarSiswaAdapter.ViewHolder> {

    private final Context context;
    private final List<String> siswaList;

    public DaftarSiswaAdapter(Context context, List<String> siswaList) {
        this.context = context;
        this.siswaList = siswaList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout for each student
        View itemView = LayoutInflater.from(context).inflate(R.layout.item_siswa, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String emailOrangtua = siswaList.get(position);
        if (emailOrangtua != null) {
            holder.emailTextView.setText(emailOrangtua); // Set the email of the parent
        }

        // You can set click listeners on moreButton if needed
        holder.moreButton.setOnClickListener(v -> {
            // Handle the click event for more options
        });
    }

    @Override
    public int getItemCount() {
        return siswaList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView emailTextView;
        ImageButton moreButton;

        public ViewHolder(View itemView) {
            super(itemView);
            // Initialize the views based on your XML layout
            emailTextView = itemView.findViewById(R.id.siswaEmailTextView); // The TextView for the parent's email
            moreButton = itemView.findViewById(R.id.moreButton); // The ImageButton for more options
        }
    }
}
