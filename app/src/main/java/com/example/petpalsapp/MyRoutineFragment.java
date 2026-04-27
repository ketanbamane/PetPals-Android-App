package com.example.petpalsapp;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MyRoutineFragment extends Fragment {

    private RecyclerView recyclerView;
    private MyRoutineAdapter adapter;
    private AppDBHelper dbHelper;
    String Logedusername;


    private ImageButton btnCalRoutine;
    private TextView tvCount, headerTitle;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_routine, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        recyclerView = view.findViewById(R.id.rvMyRoutine);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        btnCalRoutine = view.findViewById(R.id.btnCalRoutine);
        headerTitle = view.findViewById(R.id.headerTitle);

        dbHelper = new AppDBHelper(getContext());


        loadUpcomingRoutine(Logedusername);

        if (btnCalRoutine != null) {
            btnCalRoutine.setOnClickListener(v -> {
                Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                new DatePickerDialog(getContext(), (datePicker, y, m, d) -> {
                    Calendar cal = Calendar.getInstance();
                    cal.set(y, m, d);
                    SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
                    String selectedDate = sdf.format(cal.getTime());

                    loadRoutineByDate(Logedusername, selectedDate);
                }, year, month, day).show();
            });
        }

        return view;
    }

    private void loadRoutineData(String username) {
        Cursor cursor = dbHelper.getRoutineHistoryByUsername(username);
        updateUI(cursor, "All Routines");
    }

    private void loadUpcomingRoutine(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();


        String query = "SELECT r.*, a.date, a.vetName, s.drName, s.specialist " +
                "FROM routine_table r " +
                "INNER JOIN appointmnet a ON r.appointment_id = a.id " +
                "INNER JOIN specialist s ON a.vetName = s.vetName " +
                "WHERE a.patientName = ? " +
                "ORDER BY a.date ASC";

        Cursor cursor = db.rawQuery(query, new String[]{username});

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);


        String[] columns = {"routine_id", "appointment_id", "pet_name", "pet_age", "doctor_notes",
                "next_visit_date", "is_vaccination", "vaccine_name", "pdf_path",
                "vetName", "date", "drName", "specialist"};

        android.database.MatrixCursor filteredCursor = new android.database.MatrixCursor(columns);

        SimpleDateFormat dbFormat = new SimpleDateFormat("d/M/yyyy", Locale.ENGLISH);

        if (cursor.moveToFirst()) {
            do {
                try {
                    String nextVisit = cursor.getString(cursor.getColumnIndexOrThrow("next_visit_date"));
                    Calendar visitDate = Calendar.getInstance();
                    visitDate.setTime(dbFormat.parse(nextVisit));

                    // Jar visitDate (24/1) hi today (14/1) peksha mothi kiwa barobar asel
                    if (!visitDate.before(today)) {
                        filteredCursor.addRow(new Object[]{
                                cursor.getInt(cursor.getColumnIndexOrThrow("routine_id")),           // 0
                                cursor.getInt(cursor.getColumnIndexOrThrow("appointment_id")),       // 1
                                cursor.getString(cursor.getColumnIndexOrThrow("pet_name")),         // 2
                                cursor.getString(cursor.getColumnIndexOrThrow("pet_age")),          // 3
                                cursor.getString(cursor.getColumnIndexOrThrow("doctor_notes")),     // 4
                                cursor.getString(cursor.getColumnIndexOrThrow("next_visit_date")),   // 5
                                cursor.getInt(cursor.getColumnIndexOrThrow("is_vaccination")),      // 6
                                cursor.getString(cursor.getColumnIndexOrThrow("vaccine_name")),     // 7
                                cursor.getString(cursor.getColumnIndexOrThrow("pdf_path")),         // 8 (HA COLUMN MAIN AHE)
                                cursor.getString(cursor.getColumnIndexOrThrow("vetName")),          // 9
                                cursor.getString(cursor.getColumnIndexOrThrow("date")),             // 10
                                cursor.getString(cursor.getColumnIndexOrThrow("drName")),           // 11
                                cursor.getString(cursor.getColumnIndexOrThrow("specialist"))        // 12
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        // 3. UI Update
        if (filteredCursor.getCount() > 0) {
            updateUI(filteredCursor, "Upcoming Routines");
        } else {
            // Jar kahihi future routine nasel tar default sagle dakhva
            loadRoutineData(username);
        }
    }

    private void loadRoutineByDate(String username, String selectedDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT r.*, a.date, a.vetName, s.drName, s.specialist " +
                "FROM routine_table r " +
                "INNER JOIN appointmnet a ON r.appointment_id = a.id " +
                "INNER JOIN specialist s ON a.vetName = s.vetName " +
                "WHERE a.patientName = ? AND TRIM(a.date) = TRIM(?)";

        Cursor cursor = db.rawQuery(query, new String[]{username, selectedDate});
        updateUI(cursor, "Routine: " + selectedDate);
    }

    private void updateUI(Cursor cursor, String title) {
        if (headerTitle != null) headerTitle.setText(title);

        if (cursor != null && cursor.getCount() > 0) {
            adapter = new MyRoutineAdapter(getContext(), cursor);
            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setAdapter(null); // Data nasel tar list clear kara
            Toast.makeText(getContext(), "No records found for this date!", Toast.LENGTH_SHORT).show();
        }
    }
}