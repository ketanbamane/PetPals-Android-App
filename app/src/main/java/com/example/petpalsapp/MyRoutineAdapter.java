package com.example.petpalsapp;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;

public class MyRoutineAdapter extends RecyclerView.Adapter<MyRoutineAdapter.ViewHolder> {

    private Context context;
    private Cursor cursor;

    public MyRoutineAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_routine, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        // 1. Basic Columns
        String petName = cursor.getString(cursor.getColumnIndexOrThrow("pet_name"));
        String notes = cursor.getString(cursor.getColumnIndexOrThrow("doctor_notes"));
        String nextDate = cursor.getString(cursor.getColumnIndexOrThrow("next_visit_date"));
        String pdfPath = cursor.getString(cursor.getColumnIndexOrThrow("pdf_path"));
        int isVaccine = cursor.getInt(cursor.getColumnIndexOrThrow("is_vaccination"));

        // 2. Doctor Name logic (Actual Name from Specialist Table)
        String doctorRealName = cursor.getString(cursor.getColumnIndexOrThrow("drName"));
        String degree = cursor.getString(cursor.getColumnIndexOrThrow("specialist"));

        // UI Set
        holder.tvPetName.setText(petName);
        holder.tvVetName.setText("Dr. " + doctorRealName + "\n" + degree);
        holder.tvNotes.setText(notes);
        holder.tvNextDate.setText("Next Visit: " + nextDate);

        // PDF Button Logic
        if (isVaccine == 1 && pdfPath != null && !pdfPath.isEmpty()) {
            holder.btnViewCert.setVisibility(View.VISIBLE);
            holder.btnViewCert.setOnClickListener(v -> openPDF(pdfPath));
        } else {
            holder.btnViewCert.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    private void openPDF(String pdfPathFromDB) {
        String fileName = pdfPathFromDB;
        if (pdfPathFromDB != null && pdfPathFromDB.contains("/")) {
            fileName = pdfPathFromDB.substring(pdfPathFromDB.lastIndexOf("/") + 1);
        }

        File downloadFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadFolder, fileName);

        if (file.exists()) {
            try {
                Uri pathUri = FileProvider.getUriForFile(context, "com.example.petpalsapp.fileprovider", file);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(pathUri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(Intent.createChooser(intent, "View Vaccination Certificate"));
            } catch (Exception e) {
                Toast.makeText(context, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "File Not Found: " + fileName, Toast.LENGTH_LONG).show();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPetName, tvVetName, tvNotes, tvNextDate;
        Button btnViewCert;

        public ViewHolder(@NonNull View v) {
            super(v);
            tvPetName = v.findViewById(R.id.tvHistoryPetName);
            tvVetName = v.findViewById(R.id.tvHistoryVetName);
            tvNotes = v.findViewById(R.id.tvHistoryNotes);
            tvNextDate = v.findViewById(R.id.tvNextVisit);
            btnViewCert = v.findViewById(R.id.btnViewCert);
        }
    }
}