package com.example.petpalsapp;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

public class HandleAppointments extends Fragment {
    RecyclerView recyclerView;
    String role, username;
    ImageButton calButton; // Navin variable

    int[] appointmentId;
    String[] drName;
    String[] patientNames;
    String[] clinic;
    String[] time;
    String[] status;
    String[] date;
    String[] location;
    LinearLayout noData;
    TextView tvCount;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_handle_appointments, container, false);

        if (getArguments() != null) {
            username = getArguments().getString("username");
            role = getArguments().getString("userRole");
        }

        view.findViewById(R.id.btnShowAll).setOnClickListener(v -> fetchAppointment());

        recyclerView = view.findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        noData = view.findViewById(R.id.noData);
        calButton = view.findViewById(R.id.cal);
        tvCount = view.findViewById(R.id.tvCount);


        if ("Adopter".equals(role)) {
            tvCount.setVisibility(View.GONE);
            calButton.setVisibility(View.GONE);
        } else {
            calButton.setVisibility(View.VISIBLE);
            calButton.setOnClickListener(v -> {
                Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                new DatePickerDialog(getContext(), (datePicker, y, m, d) -> {


                    Calendar cal = Calendar.getInstance();
                    cal.set(y, m, d);
                    java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("MMM", java.util.Locale.ENGLISH);
                    String monthName = monthFormat.format(cal.getTime());
                    String selectedDate = d + " " + monthName + " " + y;

                    android.util.Log.d("FILTER_DATE", "Searching for: " + selectedDate);
                    fetchFilteredAppointments(selectedDate);

                }, year, month, day).show();
            });
        }

        fetchAppointment();
        return view;
    }


    private void fetchAppointment() {
        AppDBHelper dbHelper = new AppDBHelper(getContext());
        Cursor cursor;

        if ("Adopter".equals(role)) {
            cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT a.*, s.clinicname, s.location " +
                            "FROM appointmnet a " +
                            "INNER JOIN specialist s ON a.vetName = s.vetName " +
                            "WHERE a.patientName = ? AND a.status != 'Completed'",
                    new String[]{username}
            );
        } else {
            cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT a.*, s.clinicname, s.location " +
                            "FROM appointmnet a " +
                            "INNER JOIN specialist s ON a.vetName = s.vetName " +
                            "WHERE a.vetName = ? AND a.status = 'Pending'",
                    new String[]{username}
            );
            if (cursor != null) {
                int count = cursor.getCount();
                tvCount.setText(String.valueOf(count));
                if (count == 0) tvCount.setVisibility(View.GONE);
                else tvCount.setVisibility(View.VISIBLE);
            }
        }
        updateDataFromCursor(cursor);
        dbHelper.close();
    }

    private void fetchFilteredAppointments(String selectedDate) {
        AppDBHelper dbHelper = new AppDBHelper(getContext());
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT a.*, s.clinicname, s.location " +
                        "FROM appointmnet a " +
                        "INNER JOIN specialist s ON a.vetName = s.vetName " +
                        "WHERE a.vetName = ? AND a.date = ?",
                new String[]{username, selectedDate}
        );
        if (cursor != null) {
            int count = cursor.getCount();
            tvCount.setText(String.valueOf(count));
            if (count == 0) tvCount.setVisibility(View.GONE);
            else tvCount.setVisibility(View.VISIBLE);
        }
        updateDataFromCursor(cursor);
        dbHelper.close();
    }

    private void updateDataFromCursor(Cursor cursor) {
        if (cursor != null && cursor.moveToFirst()) {
            int count = cursor.getCount();

            appointmentId = new int[count];
            drName = new String[count];
            patientNames = new String[count];
            time = new String[count];
            date = new String[count];
            status = new String[count];
            clinic = new String[count];
            location = new String[count];

            int i = 0;
            do {
                appointmentId[i] = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                drName[i] = cursor.getString(cursor.getColumnIndexOrThrow("drName"));
                patientNames[i] = cursor.getString(cursor.getColumnIndexOrThrow("patientName"));
                time[i] = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                date[i] = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                status[i] = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                clinic[i] = cursor.getString(cursor.getColumnIndexOrThrow("clinicname"));
                location[i] = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                i++;
            } while (cursor.moveToNext());

            recyclerView.setVisibility(View.VISIBLE);
            noData.setVisibility(View.GONE);
            refreshList();
        } else {
            recyclerView.setVisibility(View.GONE);
            noData.setVisibility(View.VISIBLE);
        }
        if (cursor != null) cursor.close();
    }

    public void refreshList() {
        AppointmentAdopter adopter = new AppointmentAdopter(
                getContext(), role, appointmentId, drName, patientNames, clinic, time, status, date, location
        );
        recyclerView.setAdapter(adopter);
    }
}