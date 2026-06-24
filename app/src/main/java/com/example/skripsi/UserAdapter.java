package com.example.skripsi;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;
    private List<User> userListFull; // Menyimpan salinan data asli untuk pencarian

    public UserAdapter(Context context, List<User> users) {
        this.context = context;
        this.userList = users;
        this.userListFull = new ArrayList<>(users); // Membuat salinan dari userList
    }

    @Override
    public UserViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the item_user layout and create the view holder
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(UserViewHolder holder, int position) {
        User user = userList.get(position);

        // Set the data to the TextViews and buttons
        holder.emailTextView.setText(user.getEmail());
        holder.roleTextView.setText(user.getRole());
        holder.kelasTextView.setText(user.getKelas());

        // Edit button click listener
        holder.editButton.setOnClickListener(v -> {
            // Open EditAdminActivity to edit user data
            editUser(user);
        });

        // Delete button click listener
        holder.deleteButton.setOnClickListener(v -> {
            // Call deleteUser method in ViewAdminActivity to delete user
            if (context instanceof ViewAdminActivity) {
                ((ViewAdminActivity) context).deleteUserFromFirestore(user.getEmail());
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    // Method to open EditAdminActivity
    private void editUser(User user) {
        Intent intent = new Intent(context, EditAdminActivity.class);
        intent.putExtra("user_email", user.getEmail());
        intent.putExtra("user_role", user.getRole());
        intent.putExtra("user_kelas", user.getKelas()); // Add kelas to intent
        context.startActivity(intent);
    }

    // Method to update the list of users
    public void updateList(List<User> newList) {
        userList = new ArrayList<>();
        userList.addAll(newList);
        notifyDataSetChanged();
    }

    // Method to filter the users based on the search query
    public void filterList(String query) {
        List<User> filteredList = new ArrayList<>();
        for (User user : userListFull) {
            if (user.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                    user.getRole().toLowerCase().contains(query.toLowerCase()) ||
                    user.getKelas().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(user);
            }
        }
        updateList(filteredList);  // Update the list with the filtered data
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView emailTextView;
        TextView roleTextView;
        TextView kelasTextView;
        Button editButton;
        Button deleteButton;

        public UserViewHolder(View itemView) {
            super(itemView);

            emailTextView = itemView.findViewById(R.id.emailTextView);
            roleTextView = itemView.findViewById(R.id.roleTextView);
            kelasTextView = itemView.findViewById(R.id.kelasTextView);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
