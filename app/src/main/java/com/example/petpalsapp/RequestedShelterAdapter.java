package com.example.petpalsapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;

public class RequestedShelterAdapter extends RecyclerView.Adapter<RequestedShelterAdapter.ViewHolder> {

    ArrayList<String> usernames, locations, licenses, fullname, Mobile;
    Context context;
    AppDBHelper dbHelper;

    public RequestedShelterAdapter(String[] usernames, String[] locations, String[] licenses, String[] fullname, String[] Mobile, Context context) {
        this.usernames = new ArrayList<>(Arrays.asList(usernames));
        this.locations = new ArrayList<>(Arrays.asList(locations));
        this.licenses = new ArrayList<>(Arrays.asList(licenses));
        this.fullname = new ArrayList<>(Arrays.asList(fullname));
        this.Mobile = new ArrayList<>(Arrays.asList(Mobile));
        this.context = context;
        this.dbHelper = new AppDBHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_request_account, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String user = usernames.get(position);
        String phone = Mobile.get(position); // Safe number storage
        String nameOfUser = fullname.get(position);

        holder.name.setText(nameOfUser);
        holder.loc.setText(locations.get(position));
        holder.license.setText(licenses.get(position));

        // Accept Button
        holder.accept.setOnClickListener(v -> {
            boolean isUpdated = dbHelper.updateApprovalStatus(user, "Approved");
            if (isUpdated) {
                String msg = "Hello " + nameOfUser + ", your account request has been Approved by Admin. You can now list pets.";
                SentMessageClass.SentMessage(phone, msg);

                Toast.makeText(context, user + " Approved!", Toast.LENGTH_SHORT).show();
                removeItem(holder.getAdapterPosition());
            }
        });

        // Reject Button
        holder.reject.setOnClickListener(v -> {
            boolean isUpdated = dbHelper.updateApprovalStatus(user, "Rejected");
            if (isUpdated) {
                // Reject message badalla
                String msg = "Hello " + nameOfUser + ", your account request has been Rejected by Admin. Contact support for details.";
                SentMessageClass.SentMessage(phone, msg);

                Toast.makeText(context, user + " Rejected", Toast.LENGTH_SHORT).show();
                removeItem(holder.getAdapterPosition());
            }
        });
    }

    private void removeItem(int position) {
        if (position >= 0 && position < usernames.size()) {
            usernames.remove(position);
            locations.remove(position);
            licenses.remove(position);
            fullname.remove(position); // Navin Add kele
            Mobile.remove(position);   // Navin Add kele

            notifyItemRemoved(position);
            notifyItemRangeChanged(position, usernames.size());
        }
    }

    @Override
    public int getItemCount() {
        return usernames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, loc, license;
        Button accept, reject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            loc = itemView.findViewById(R.id.location);
            license = itemView.findViewById(R.id.license);
            accept = itemView.findViewById(R.id.accept);
            reject = itemView.findViewById(R.id.reject);
        }
    }
}