package com.example.petpalsapp;

import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

public class SeeAdopter extends Fragment {
    Button btnActive, btnBlocked;
    RecyclerView recyclerView;
    String[] username, Email, Mobile;
    LinearLayout NoDATA;
    private final int REQUEST_SMS_CODE = 13;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_see_adopter, container, false);

        btnActive = view.findViewById(R.id.Active);
        btnBlocked = view.findViewById(R.id.Block);
        recyclerView = view.findViewById(R.id.recyclerView);
        NoDATA = view.findViewById(R.id.noDatas);

        // Initial Data Display (Active)
        btnActive.setBackgroundColor(getResources().getColor(R.color.blue));
        btnBlocked.setBackgroundColor(getResources().getColor(R.color.white));

        fetchAdoptersByState("Active");
        setupAdapter("Active");

        // Active Button Click
        btnActive.setOnClickListener(v -> {
            btnActive.setBackgroundColor(getResources().getColor(R.color.blue));
            btnBlocked.setBackgroundColor(getResources().getColor(R.color.white));
            fetchAdoptersByState("Active");
            setupAdapter("Active");
        });


        btnBlocked.setOnClickListener(v -> {
            btnActive.setBackgroundColor(getResources().getColor(R.color.white));
            btnBlocked.setBackgroundColor(getResources().getColor(R.color.blue));
            fetchAdoptersByState("Blocked");
            setupAdapter("Blocked");
        });

        return view;
    }

    // Code clean karnyasathi adapter setup cha separate function
    private void setupAdapter(String state) {
        AdopterAdapter adapter = new AdopterAdapter(username, Email, Mobile, state, getContext());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void fetchAdoptersByState(String state) {
        AppDBHelper dbHelper = new AppDBHelper(getContext());
        String query = "SELECT username, email, mobile FROM appuser WHERE role = 'Adopter' AND accountState = ?";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{state});

        if (cursor != null && cursor.moveToFirst()) {
            recyclerView.setVisibility(View.VISIBLE);
            NoDATA.setVisibility(View.GONE);

            int count = cursor.getCount();
            username = new String[count];
            Email = new String[count];
            Mobile = new String[count];

            int i = 0;
            do {
                username[i] = cursor.getString(0);
                Email[i] = cursor.getString(1);
                Mobile[i] = cursor.getString(2);
                i++;
            } while (cursor.moveToNext());
        } else {
            username = new String[0];
            Email = new String[0];
            Mobile = new String[0];
            recyclerView.setVisibility(View.GONE);
            NoDATA.setVisibility(View.VISIBLE);
        }

        if (cursor != null) cursor.close();
        dbHelper.close();
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Permission granted logic
        }
    }
}