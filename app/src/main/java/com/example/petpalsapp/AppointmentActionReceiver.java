package com.example.petpalsapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AppointmentActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        int appointmentId = intent.getIntExtra("appointmentId", -1);
        String action = intent.getStringExtra("action");

        if (appointmentId == -1 || action == null) return;

        AppDBHelper db = new AppDBHelper(context);

        switch (action) {
            case "COMING":
                db.updateAppointmentStatus(appointmentId, "In Progress");

                Intent comingIntent = new Intent("APPOINTMENT_COMING");
                comingIntent.putExtra("appointmentId", appointmentId);
                comingIntent.setPackage(context.getPackageName());
                context.sendBroadcast(comingIntent);

                Toast.makeText(context, "You marked as Coming. Please go to the cabin.", Toast.LENGTH_LONG).show();
                break;


            case "PASS":
                db.updateAppointmentStatus(appointmentId, "Passed");

                Intent i = new Intent("APPOINTMENT_PASSED");
                i.putExtra("appointmentId", appointmentId);
                i.setPackage(context.getPackageName()); // 🛠️ Fakt aplya app la pathva
                context.sendBroadcast(i);

                Toast.makeText(context, "You passed your turn", Toast.LENGTH_SHORT).show();
                break;
        }
    }
}
