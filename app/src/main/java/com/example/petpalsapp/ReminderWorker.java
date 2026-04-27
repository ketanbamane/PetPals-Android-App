package com.example.petpalsapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        android.util.Log.d("REMINDER_STATUS", "WORKER TRIGGERED! 🚀");

        String petName = getInputData().getString("petName");
        String drName = getInputData().getString("drName");

        // 🚩 Fallback values jar data bhetla nahi tar
        if (petName == null) petName = "Pet";
        if (drName == null) drName = "Doctor";

        sendNotification(petName, drName);
        return Result.success();
    }

    private void sendNotification(String petName, String drName) {
        String channelId = "appointment_channel"; // Adapter sobat match pahije
        Context ctx = getApplicationContext();

        NotificationManager manager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Appointment Updates", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(ctx, LoginPage.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(ctx, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, channelId)
                // 🚩 Testing sathi standard Android icon vapra
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Appointment Reminder! 🐾")
                .setContentText("Health is happiness! 🙌😊 " + petName + "'s checkup with Dr. " + drName + "\n is scheduled for tomorrow. Don't forget to visit! 🏥")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL) // Vibration ani Sound sathi
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Unique ID dya mhanje notifications overwrite honar nahit
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}