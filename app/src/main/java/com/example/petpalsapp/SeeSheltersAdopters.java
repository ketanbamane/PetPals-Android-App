package com.example.petpalsapp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

public class SeeSheltersAdopters extends RecyclerView.Adapter<SeeSheltersAdopters.ViewHolder> {

    private ArrayList<String> usernames, locations, licenses, status, fullname, Mobile;
    private Context context;

    public SeeSheltersAdopters(String[] usernames, String[] locations, String[] licenses, String[] status, String[] fullname, String[] Mobile, Context context) {
        this.usernames = new ArrayList<>(Arrays.asList(usernames));
        this.locations = new ArrayList<>(Arrays.asList(locations));
        this.licenses = new ArrayList<>(Arrays.asList(licenses));
        this.status = new ArrayList<>(Arrays.asList(status));
        this.fullname = new ArrayList<>(Arrays.asList(fullname));
        this.Mobile = new ArrayList<>(Arrays.asList(Mobile));
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recyclerview_see_shelters, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.name.setText(fullname.get(position));
        holder.loc.setText(locations.get(position));
        holder.license.setText(licenses.get(position));

        holder.itemView.setOnLongClickListener(v -> {
            showBlockDialog(holder.getAdapterPosition());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return usernames != null ? usernames.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, loc, license;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            loc = itemView.findViewById(R.id.address);
            license = itemView.findViewById(R.id.license);
        }
    }

    private void showBlockDialog(int position) {
        if (position == RecyclerView.NO_POSITION) return;

        String username = usernames.get(position);
        String nameOfUser = fullname.get(position);
        String phone = Mobile.get(position); // Safe number storage before removal

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Block User");
        builder.setMessage("Are you sure you want to block " + nameOfUser + "?");

        builder.setPositiveButton("Block", (dialog, which) -> {
            AppDBHelper db = new AppDBHelper(context);
            boolean success = db.updateAccountState(username, "Blocked");

            if (success) {
                // 1. SMS Pathva (List update karnyaadhi)
                String msg = "Hello " + nameOfUser + ", your account has been blocked by Admin for security reasons.";
                SentMessageClass.SentMessage(phone, msg);

                Toast.makeText(context, "User Blocked Successfully!", Toast.LENGTH_SHORT).show();
                removeItem(position);
            } else {
                Toast.makeText(context, "Failed to block user.", Toast.LENGTH_SHORT).show();
            }
            db.close();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void removeItem(int position) {
        if (position >= 0 && position < usernames.size()) {
            usernames.remove(position);
            locations.remove(position);
            licenses.remove(position);
            status.remove(position);
            fullname.remove(position);
            Mobile.remove(position);

            notifyItemRemoved(position);
            notifyItemRangeChanged(position, usernames.size());
        }
    }
}