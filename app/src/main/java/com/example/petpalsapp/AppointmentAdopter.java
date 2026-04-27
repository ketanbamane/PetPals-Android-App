package com.example.petpalsapp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AppointmentAdopter extends RecyclerView.Adapter<AppointmentAdopter.MyViewHolder> {

    private Context context;
    private int[] appointmentId;
    private String[] drName, patientNames, clinic, time, status, date, location; // Added patientNames
    private String role;

    public AppointmentAdopter(Context context,
                              String role,
                              int[] appointmentId,
                              String[] drName,
                              String[] patientNames, // Added in Constructor
                              String[] clinic,
                              String[] time,
                              String[] status,
                              String[] date,
                              String[] location) {

        this.context = context;
        this.role = role;
        this.appointmentId = appointmentId;
        this.drName = drName;
        this.patientNames = patientNames; // Initialize
        this.clinic = clinic;
        this.time = time;
        this.status = status;
        this.date = date;
        this.location = location;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_see_appointments, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {


        if ("Adopter".equals(role)) {
            holder.tvDrName.setText("Dr. " + drName[position]);
        } else {
            holder.tvDrName.setText("Patient: " + patientNames[position]);
        }

        holder.tvClinic.setText(clinic[position]);
        holder.tvLocation.setText(location[position]);
        holder.tvDateTime.setText(date[position] + ", " + time[position]);
        holder.tvStatus.setText(status[position]);

        if (role.equals("Adopter")) {
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnReject.setText("Cancel Appointment");
        } else {
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnReject.setText("Reject");
        }

        if ("Accepted".equals(status[position])) {
            holder.btnAccept.setVisibility(View.GONE);
        }
        if ("Completed".equals(status[position])){
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
        }

        holder.btnAccept.setOnClickListener(v -> {
            AppDBHelper db = new AppDBHelper(context);
            db.updateAppointmentStatus(appointmentId[position], "Accepted");
            status[position] = "Accepted";
            notifyItemChanged(position);
            sendAcceptNotification(drName[position], date[position], time[position]);
        });

        holder.btnReject.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Appointment")
                    .setMessage("Are you sure you want to delete this?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        AppDBHelper db = new AppDBHelper(context);
                        if (db.deleteAppointment(appointmentId[position])) {
                            removeItem(position);
                            notifyItemRemoved(position);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return appointmentId == null ? 0 : appointmentId.length;
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDrName, tvClinic, tvLocation, tvDateTime, tvStatus;
        Button btnAccept, btnReject;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDrName = itemView.findViewById(R.id.drName);
            tvClinic = itemView.findViewById(R.id.clinicName);
            tvLocation = itemView.findViewById(R.id.location);
            tvDateTime = itemView.findViewById(R.id.appointmentDateTime);
            tvStatus = itemView.findViewById(R.id.status);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }

    private void removeItem(int position) {
        int newSize = appointmentId.length - 1;
        int[] newIds = new int[newSize];
        String[] newDr = new String[newSize];
        String[] newPatient = new String[newSize];
        String[] newClinic = new String[newSize];
        String[] newTime = new String[newSize];
        String[] newDate = new String[newSize];
        String[] newStatus = new String[newSize];
        String[] newLocation = new String[newSize];

        int j = 0;
        for (int i = 0; i < appointmentId.length; i++) {
            if (i == position) continue;
            newIds[j] = appointmentId[i];
            newDr[j] = drName[i];
            newPatient[j] = patientNames[i];
            newClinic[j] = clinic[i];
            newTime[j] = time[i];
            newDate[j] = date[i];
            newStatus[j] = status[i];
            newLocation[j] = location[i];
            j++;
        }

        appointmentId = newIds;
        drName = newDr;
        patientNames = newPatient;
        clinic = newClinic;
        time = newTime;
        date = newDate;
        status = newStatus;
        location = newLocation;
    }
    private void sendAcceptNotification(String doctor, String date, String time) {
        android.app.NotificationChannel channel = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            channel = new android.app.NotificationChannel("ACCEPT_CHANNEL", "Appointment", android.app.NotificationManager.IMPORTANCE_HIGH);
            android.app.NotificationManager manager = context.getSystemService(android.app.NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(context, "ACCEPT_CHANNEL")
                .setSmallIcon(R.drawable.article)
                .setContentTitle("Appointment Accepted! ✅")
                .setContentText("Dr. " + doctor + " has accepted your appointment for " + date + " at " + time)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        androidx.core.app.NotificationManagerCompat notificationManager = androidx.core.app.NotificationManagerCompat.from(context);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}