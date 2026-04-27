package com.example.petpalsapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TodaysAppointmentsFragment extends Fragment {

    RecyclerView recyclerView;
    TextView tvNoAppointments;
    AppDBHelper db;
    DoctorTodayAdapter adapter;
    LinearLayout noData;


    ArrayList<Integer> appointmentIds = new ArrayList<>();
    ArrayList<String> patientNames = new ArrayList<>();
    ArrayList<String> times = new ArrayList<>();
    ArrayList<String> statusList = new ArrayList<>();
    ArrayList<String> reasons = new ArrayList<>();

    String vetName;

    private final BroadcastReceiver passReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int appointmentId = intent.getIntExtra("appointmentId", -1);
            if (adapter != null && appointmentId != -1) {
                adapter.onPatientPassed(appointmentId);
            }
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_todays_appointments, container, false);

        recyclerView = view.findViewById(R.id.recyclerTodayAppointments);
        tvNoAppointments = view.findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        noData = view.findViewById(R.id.noData);


        db = new AppDBHelper(getContext());

        if (getArguments() != null) {
            vetName = getArguments().getString("username");
        }

        loadTodayAppointments();

        // Register broadcast for patient PASS
        getContext().registerReceiver(passReceiver, new IntentFilter("APPOINTMENT_PASSED"));

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        getContext().unregisterReceiver(passReceiver);
    }

    private void loadTodayAppointments() {

        appointmentIds.clear();
        patientNames.clear();
        times.clear();
        statusList.clear();
        reasons.clear();

        String todayDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        Cursor cursor = db.getTodaysAppointmentsForVet(vetName, todayDate);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                appointmentIds.add(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                patientNames.add(cursor.getString(cursor.getColumnIndexOrThrow("patientName")));
                times.add(cursor.getString(cursor.getColumnIndexOrThrow("time")));
                statusList.add(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                reasons.add(cursor.getString(cursor.getColumnIndexOrThrow("reason")));
            } while (cursor.moveToNext());
            cursor.close();

            adapter = new DoctorTodayAdapter(
                    getContext(),
                    appointmentIds,
                    patientNames,
                    times,
                    statusList,
                    reasons,
                    db
            );

            recyclerView.setAdapter(adapter);
            recyclerView.setVisibility(View.VISIBLE);
            tvNoAppointments.setVisibility(View.GONE);

        } else {
            recyclerView.setVisibility(View.GONE);
            tvNoAppointments.setVisibility(View.VISIBLE);
            noData.setVisibility(View.VISIBLE);
        }
    }
}
