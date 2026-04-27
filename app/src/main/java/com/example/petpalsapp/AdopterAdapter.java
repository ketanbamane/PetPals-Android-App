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

public class AdopterAdapter extends RecyclerView.Adapter<AdopterAdapter.ViewHolder> {

    private ArrayList<String> usernames, emails, mobiles;
    private Context context;
    private String currentState;

    public AdopterAdapter(String[] usernames, String[] emails, String[] mobiles, String currentState, Context context) {

        this.usernames = usernames != null ? new ArrayList<>(Arrays.asList(usernames)) : new ArrayList<>();
        this.emails = emails != null ? new ArrayList<>(Arrays.asList(emails)) : new ArrayList<>();
        this.mobiles = mobiles != null ? new ArrayList<>(Arrays.asList(mobiles)) : new ArrayList<>();
        this.currentState = currentState;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_see_adopter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.name.setText(usernames.get(position));
        holder.email.setText(emails.get(position));
        holder.mobile.setText(mobiles.get(position));


        holder.itemView.setOnLongClickListener(v -> {
            showActionDialog(holder.getAdapterPosition());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return usernames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, email, mobile;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            email = itemView.findViewById(R.id.email);
            mobile = itemView.findViewById(R.id.mobile);
        }
    }

    private void showActionDialog(int position) {
        if (position == RecyclerView.NO_POSITION) return;

        String username = usernames.get(position);
        String userMobile = mobiles.get(position);

        String action = currentState.equals("Active") ? "Block" : "Unblock";
        String newState = currentState.equals("Active") ? "Blocked" : "Active";

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(action + " Adopter");
        builder.setMessage("Do you want to " + action + " " + username + "?");

        builder.setPositiveButton("Yes", (dialog, which) -> {
            AppDBHelper db = new AppDBHelper(context);
            boolean success = db.updateAccountState(username, newState);

            if (success) {

                String msg = "Your account has been " + action + "ed by Admin.";
                SentMessageClass.SentMessage(userMobile, msg);
                Toast.makeText(context, "User " + action + "ed!", Toast.LENGTH_SHORT).show();
                removeItem(position);
            } else {
                Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
            db.close();
        });

        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void removeItem(int position) {
        if (position >= 0 && position < usernames.size()) {
            usernames.remove(position);
            emails.remove(position);
            mobiles.remove(position);

            notifyItemRemoved(position);
            notifyItemRangeChanged(position, usernames.size());
        }
    }
}