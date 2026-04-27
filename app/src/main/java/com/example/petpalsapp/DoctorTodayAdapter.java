package com.example.petpalsapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.app.PendingIntent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class DoctorTodayAdapter extends RecyclerView.Adapter<DoctorTodayAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Integer> appointmentIds;
    private ArrayList<String> patientNames, times, statusList, reasons;
    private AppDBHelper db;
    private Handler handler = new Handler(Looper.getMainLooper());

    private final BroadcastReceiver updateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("APPOINTMENT_PASSED".equals(action)) {
                int appId = intent.getIntExtra("appointmentId", -1);
                onPatientPassed(appId);
            } else if ("APPOINTMENT_COMING".equals(action)) {
                handler.removeCallbacksAndMessages(null);
                int appId = intent.getIntExtra("appointmentId", -1);
                int pos = findPositionById(appId);
                if (pos != -1) {
                    statusList.set(pos, "In Progress");
                    notifyItemChanged(pos);
                }
            }
        }
    };

    public DoctorTodayAdapter(Context context,
                              ArrayList<Integer> appointmentIds,
                              ArrayList<String> patientNames,
                              ArrayList<String> times,
                              ArrayList<String> statusList,
                              ArrayList<String> reasons,
                              AppDBHelper db) {
        this.context = context;
        this.appointmentIds = appointmentIds;
        this.patientNames = patientNames;
        this.times = times;
        this.statusList = statusList;
        this.reasons = reasons;
        this.db = db;

        IntentFilter filter = new IntentFilter();
        filter.addAction("APPOINTMENT_PASSED");
        filter.addAction("APPOINTMENT_COMING");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(updateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(updateReceiver, filter);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.recyclerview_todays_patients, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        android.transition.TransitionManager.beginDelayedTransition((ViewGroup) h.itemView);

        h.tvPatient.setText(patientNames.get(position));
        h.tvTime.setText(times.get(position));
        h.tvStatus.setText(statusList.get(position));
        h.tvReason.setText(reasons.get(position));
        h.tvToken.setText("Token #" + (position + 1));

        if ("In Progress".equals(statusList.get(position))) {
            h.btnGiveRoutine.setVisibility(View.VISIBLE);
        } else {
            h.btnGiveRoutine.setVisibility(View.GONE);
        }

        h.btnCome.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            db.updateAppointmentStatus(appointmentIds.get(pos), "In Progress");
            statusList.set(pos, "In Progress");
            notifyItemChanged(pos);
            sendComeNotification(pos);

            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(() -> autoPass(appointmentIds.get(pos)), 30_000);
        });

        h.btnGiveRoutine.setOnClickListener(v -> {
            View view = LayoutInflater.from(context).inflate(R.layout.dialog_give_routine, null);
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(context).setView(view).create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            EditText etPetNameManual = view.findViewById(R.id.etPetNameManual);
            EditText etPetAgeManual = view.findViewById(R.id.etPetAgeManual);
            EditText etNextDate = view.findViewById(R.id.etNextDate);
            CheckBox cbVaccine = view.findViewById(R.id.cbIsVaccination);
            EditText etdrNote=view.findViewById(R.id.etRoutineNotes);
            LinearLayout layoutVaccine = view.findViewById(R.id.layoutVaccineInfo);
            EditText etVaccineName = view.findViewById(R.id.etVaccineName);
            com.github.gcacace.signaturepad.views.SignaturePad signaturePad = view.findViewById(R.id.signature_pad);
            TextView btnClearSign = view.findViewById(R.id.btnClearSign);
            Button btnSave = view.findViewById(R.id.btnSaveRoutine);
            Spinner spinnerAgeUnit = view.findViewById(R.id.spinnerAgeUnit);

            String[] units = {"Days", "Weeks", "Months", "Years"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, units);
            spinnerAgeUnit.setAdapter(adapter);

            etNextDate.setOnClickListener(v1 -> {
                java.util.Calendar c = java.util.Calendar.getInstance();
                new android.app.DatePickerDialog(context, (view1, year, month, day) ->
                        etNextDate.setText(day + "/" + (month + 1) + "/" + year),
                        c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
            });

            cbVaccine.setOnCheckedChangeListener((buttonView, isChecked) -> layoutVaccine.setVisibility(isChecked ? View.VISIBLE : View.GONE));
            btnClearSign.setOnClickListener(v1 -> signaturePad.clear());

            btnSave.setOnClickListener(v1 -> {
                String pName = etPetNameManual.getText().toString().trim();
                String ageValue = etPetAgeManual.getText().toString().trim();
                String ageUnit = spinnerAgeUnit.getSelectedItem().toString();
                String nextDate = etNextDate.getText().toString().trim();
                String vName = etVaccineName.getText().toString().trim();
                Bitmap signatureBitmap = signaturePad.getSignatureBitmap();
                String drNote=etdrNote.getText().toString().trim();


                String pAge = ageValue + " " + ageUnit;

                if (pName.isEmpty() || ageValue.isEmpty() || nextDate.isEmpty() || signaturePad.isEmpty()) {
                    Toast.makeText(context, "All fields are required!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int appId = appointmentIds.get(h.getBindingAdapterPosition());


                String finalFileName = "Cert_" + appId + "_" + System.currentTimeMillis() + ".pdf";
                String signaturePath = saveSignature(signatureBitmap, appId);
                int isVaccine = cbVaccine.isChecked() ? 1 : 0;

                long result = db.addRoutine(appId, pName, pAge, "Notes: " + drNote, nextDate, isVaccine, vName, signaturePath, finalFileName);

                if (result != -1) {
                    if (cbVaccine.isChecked()) {

                        generateVaccinationPDF(pName, pAge, vName, nextDate, signatureBitmap, finalFileName);
                    }
                    removeItem(h.getBindingAdapterPosition());
                    notifyDataSetChanged();
                    dialog.dismiss();
                    Toast.makeText(context, "Routine Saved Successfully!", Toast.LENGTH_SHORT).show();
                    try {

                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                        java.util.Date visitDate = sdf.parse(nextDate);

                        if (visitDate != null) {

                            long delay = visitDate.getTime() - System.currentTimeMillis() - (24 * 60 * 60 * 1000);


                            if (delay < 0) delay = 1000;
                           // long delay=10000;

                            String realDrName = db.getDoctorNameByAppointmentId(appId);
                            androidx.work.Data inputData = new androidx.work.Data.Builder()
                                    .putString("petName", pName)
                                    .putString("drName", realDrName) // Ithe tu Dr cha real name pass karu shakto
                                    .build();


                            androidx.work.OneTimeWorkRequest reminderRequest = new androidx.work.OneTimeWorkRequest.Builder(ReminderWorker.class)
                                    .setInitialDelay(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
                                    .setInputData(inputData)
                                    .addTag("reminder_" + appId)
                                    .build();

                            androidx.work.WorkManager.getInstance(context.getApplicationContext()).enqueue(reminderRequest);

                            android.util.Log.d("REMINDER", "Reminder Scheduled with delay: " + delay + "ms");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        android.util.Log.e("REMINDER", "Error scheduling reminder: " + e.getMessage());
                    }
                } else {
                    Toast.makeText(context, "Database Error!", Toast.LENGTH_SHORT).show();
                }
            });
            dialog.show();
        });

        h.btnComplete.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            handler.removeCallbacksAndMessages(null);
            db.updateAppointmentStatus(appointmentIds.get(pos), "Completed");
            removeItem(pos);
            notifyDataSetChanged();
        });

        h.btnPass.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            onPatientPassed(appointmentIds.get(pos));
        });
    }

    @Override
    public int getItemCount() { return appointmentIds == null ? 0 : appointmentIds.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatient, tvTime, tvStatus, tvReason, tvToken;
        Button btnCome, btnPass, btnComplete, btnGiveRoutine;
        ViewHolder(@NonNull View v) {
            super(v);
            tvPatient = v.findViewById(R.id.tvPatientName);
            tvTime = v.findViewById(R.id.tvTime);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvReason = v.findViewById(R.id.tvReason);
            tvToken = v.findViewById(R.id.tvToken);
            btnCome = v.findViewById(R.id.btnCome);
            btnPass = v.findViewById(R.id.btnPass);
            btnComplete = v.findViewById(R.id.btnComplete);
            btnGiveRoutine = v.findViewById(R.id.btnGiveRoutine);
        }
    }

    private void removeItem(int position) {
        appointmentIds.remove(position);
        patientNames.remove(position);
        times.remove(position);
        statusList.remove(position);
        reasons.remove(position);
    }

    private void swapWithNext(int pos) {
        swap(appointmentIds, pos, pos + 1);
        swap(patientNames, pos, pos + 1);
        swap(times, pos, pos + 1);
        swap(statusList, pos, pos + 1);
        swap(reasons, pos, pos + 1);
    }

    private <T> void swap(ArrayList<T> list, int i, int j) {
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    private int findPositionById(int id) { return appointmentIds.indexOf(id); }

    private void autoPass(int appointmentId) {
        onPatientPassed(appointmentId);
        sendAutoPassNotification(appointmentId);
    }

    public void onPatientPassed(int appointmentId) {
        handler.removeCallbacksAndMessages(null);
        handler.post(() -> {
            int pos = findPositionById(appointmentId);
            if (pos != -1 && pos < appointmentIds.size() - 1) {
                db.updateAppointmentStatus(appointmentId, "Passed");
                statusList.set(pos, "Passed");
                swapWithNext(pos);
                notifyItemMoved(pos, pos + 1);
                new Handler().postDelayed(() -> notifyItemRangeChanged(pos, 2), 300);
                Toast.makeText(context, "Turn Passed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendComeNotification(int pos) {
        Intent comingI = new Intent(context, AppointmentActionReceiver.class);
        comingI.putExtra("appointmentId", appointmentIds.get(pos)).putExtra("action", "COMING");
        PendingIntent comingPI = PendingIntent.getBroadcast(context, appointmentIds.get(pos), comingI, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent passI = new Intent(context, AppointmentActionReceiver.class);
        passI.putExtra("appointmentId", appointmentIds.get(pos)).putExtra("action", "PASS");
        PendingIntent passPI = PendingIntent.getBroadcast(context, appointmentIds.get(pos) + 1000, passI, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(context, "appointment_channel")
                .setSmallIcon(R.drawable.article).setContentTitle("Doctor is ready").setContentText("Tap Coming or Pass")
                .setPriority(NotificationCompat.PRIORITY_HIGH).addAction(0, "Coming", comingPI).addAction(0, "Pass", passPI).setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(appointmentIds.get(pos), b.build());
    }

    private void sendAutoPassNotification(int id) {
        Intent i = new Intent(context, AppointmentActionReceiver.class);
        i.putExtra("appointmentId", id).putExtra("action", "PASS");
        context.sendBroadcast(i);
    }

    private void generateVaccinationPDF(String petName, String petAge, String vaccineName, String nextDate, Bitmap signatureBitmap, String fileName) {
        PdfDocument mypdfDocument = new PdfDocument();
        int pageWidth = 842;
        int pageHeight = 595;

        PdfDocument.PageInfo myPageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
        PdfDocument.Page myPage = mypdfDocument.startPage(myPageInfo);
        Canvas canvas = myPage.getCanvas();
        Paint myPaint = new Paint();
        myPaint.setAntiAlias(true);

        try {
            Bitmap bmp = BitmapFactory.decodeResource(context.getResources(), R.drawable.certificate_border);
            if (bmp != null) {
                canvas.drawBitmap(Bitmap.createScaledBitmap(bmp, pageWidth, pageHeight, false), 0, 0, myPaint);
            } else {
                drawManualBorder(canvas, pageWidth, pageHeight, myPaint);
            }
        } catch (Exception e) {
            drawManualBorder(canvas, pageWidth, pageHeight, myPaint);
        }

        myPaint.setTextSize(36);
        myPaint.setFakeBoldText(true);
        myPaint.setColor(android.graphics.Color.parseColor("#1B5E20"));
        myPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("VACCINATION CERTIFICATE", pageWidth / 2, 90, myPaint);

        myPaint.setTextAlign(Paint.Align.LEFT);
        myPaint.setColor(android.graphics.Color.BLACK);
        myPaint.setFakeBoldText(false);
        myPaint.setTextSize(22);

        int startX = 150;
        canvas.drawText("This is to certify that the pet named", startX, 190, myPaint);
        myPaint.setTextSize(32);
        myPaint.setFakeBoldText(true);
        canvas.drawText(petName, startX, 240, myPaint);
        myPaint.setTextSize(20);
        myPaint.setFakeBoldText(false);
        myPaint.setColor(android.graphics.Color.GRAY);
        canvas.drawText("Age: " + petAge, startX, 275, myPaint);
        myPaint.setColor(android.graphics.Color.BLACK);
        myPaint.setTextSize(22);
        canvas.drawText("has been successfully vaccinated against", startX, 340, myPaint);
        myPaint.setTextSize(28);
        myPaint.setFakeBoldText(true);
        myPaint.setColor(android.graphics.Color.parseColor("#1565C0"));
        canvas.drawText(vaccineName, startX, 380, myPaint);

        if (signatureBitmap != null && signatureBitmap.getWidth() > 0) {
            try {
                Bitmap scaledSign = Bitmap.createScaledBitmap(signatureBitmap, 200, 100, false);
                canvas.drawBitmap(scaledSign, 550, 420, myPaint);
            } catch (Exception e) { e.printStackTrace(); }
        }

        myPaint.setFakeBoldText(false);
        myPaint.setColor(android.graphics.Color.BLACK);
        myPaint.setTextSize(18);
        canvas.drawText("Issued Date: " + nextDate, startX, 510, myPaint);
        myPaint.setStrokeWidth(2);
        canvas.drawLine(550, 500, 750, 500, myPaint);
        myPaint.setTextSize(16);
        myPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Authorized Veterinarian", 650, 525, myPaint);

        mypdfDocument.finishPage(myPage);

        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        try {
            mypdfDocument.writeTo(new FileOutputStream(file));
            mypdfDocument.close();
            Toast.makeText(context, "Certificate Saved: " + fileName, Toast.LENGTH_LONG).show();
            openGeneratedPDF(file);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Error saving PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void drawManualBorder(Canvas canvas, int w, int h, Paint p) {
        canvas.drawColor(android.graphics.Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(12);
        p.setColor(android.graphics.Color.parseColor("#2E7D32"));
        canvas.drawRect(30, 30, w - 30, h - 30, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void openGeneratedPDF(File file) {
        try {
            android.net.Uri pdfUri = androidx.core.content.FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(intent, "View Certificate"));
        } catch (Exception e) {
            Toast.makeText(context, "Cannot open PDF.", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveSignature(Bitmap bitmap, int appId) {
        File directory = new File(context.getFilesDir(), "Signatures");
        if (!directory.exists()) directory.mkdirs();
        File file = new File(directory, "Signature_" + appId + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}