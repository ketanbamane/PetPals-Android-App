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

public class BlockedVSAdapter extends RecyclerView.Adapter<BlockedVSAdapter.ViewHolder> {

    private ArrayList<String> usernames, locations, licenses, status, fullname, Mobile;
    private Context context;

    public BlockedVSAdapter(String[] usernames, String[] locations, String[] licenses, String[] status, String[] fullname, String[] Mobile, Context context) {
        this.usernames = new ArrayList<>(Arrays.asList(usernames));
        this.locations = new ArrayList<>(Arrays.asList(locations));
        this.licenses = new ArrayList<>(Arrays.asList(licenses));
        this.status = new ArrayList<>(Arrays.asList(status));
        this.fullname = new ArrayList<>(Arrays.asList(fullname));
        this.Mobile = new ArrayList<>(Arrays.asList(Mobile)); // Mobile list initialize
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
            showUnblockDialog(holder.getAdapterPosition());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return usernames.size();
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

    private void showUnblockDialog(int position) {
        if (position == RecyclerView.NO_POSITION) return;

        String username = usernames.get(position);
        String nameOfUser = fullname.get(position);
        String phone = Mobile.get(position); // SMS sathi number baher kadhla

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Unblock User");
        builder.setMessage("Do you want to Unblock " + nameOfUser + " and set to Active?");

        builder.setPositiveButton("Unblock/Active", (dialog, which) -> {
            AppDBHelper db = new AppDBHelper(context);
            boolean success = db.updateAccountState(username, "Active");

            if (success) {
                // 1. SMS Pathva (Remove karnyaadhi)
                String msg = "Hello " + nameOfUser + ", your account has been Unblocked by Admin. You can now login.";
                SentMessageClass.SentMessage(phone, msg);

                // 2. UI update
                Toast.makeText(context, "User is now Active!", Toast.LENGTH_SHORT).show();
                removeItem(position);
            } else {
                Toast.makeText(context, "Failed to update status in Database.", Toast.LENGTH_SHORT).show();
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