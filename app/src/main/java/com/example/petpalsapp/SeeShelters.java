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

public class SeeShelters extends Fragment {
    Button Approved, Requested, btnBlocked;
    RecyclerView recyclerView;
    LinearLayout NoDTA;
    private final int REQUEST_SMS_CODE = 14;
    String[] shelterUsernames, shelterLocations, shelterLicenses, shelterStatus, shelterFullname, shelterMobile;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_see_shelters, container, false);

        // UI Initialization
        Approved = view.findViewById(R.id.shelter1);
        Requested = view.findViewById(R.id.Request);
        btnBlocked = view.findViewById(R.id.Blocked);
        recyclerView = view.findViewById(R.id.recyclerView);
        NoDTA = view.findViewById(R.id.noData);

        updateUI(Approved);
        fetchData("Approved", false);
        setAdapter(false);

        Approved.setOnClickListener(v -> {
            updateUI(Approved);
            fetchData("Approved", false);
            setAdapter(false);
        });

        Requested.setOnClickListener(v -> {
            updateUI(Requested);
            fetchData("Pending", false);

            RequestedShelterAdapter reqAdapter = new RequestedShelterAdapter(
                    shelterUsernames, shelterLocations, shelterLicenses, shelterFullname, shelterMobile, getContext());
            recyclerView.setAdapter(reqAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        });

        btnBlocked.setOnClickListener(v -> {
            updateUI(btnBlocked);
            fetchData("Blocked", true);
            BlockedVSAdapter adapter = new BlockedVSAdapter(
                    shelterUsernames, shelterLocations, shelterLicenses, shelterStatus, shelterFullname, shelterMobile, getContext());
            recyclerView.setAdapter(adapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        });

        return view;
    }

    private void fetchData(String statusFilter, boolean isBlockedTab) {
        AppDBHelper dbHelper = new AppDBHelper(getContext());
        Cursor cursor;

        if (isBlockedTab) {
            // Added space before FROM and after comma to fix syntax
            String query = "SELECT u.username, a.full_name, a.location_address, a.license_number, a.approval_status, u.mobile " +
                    "FROM appuser u " +
                    "INNER JOIN authentication_info a ON u.username = a.username_fk " +
                    "WHERE u.role = 'Shelter' AND u.accountState = 'Blocked'";
            cursor = dbHelper.getReadableDatabase().rawQuery(query, null);
        } else {
            // Added space before FROM and fixed the comma before u.mobile
            String query = "SELECT u.username, a.full_name, a.location_address, a.license_number, a.approval_status, u.mobile " +
                    "FROM appuser u " +
                    "INNER JOIN authentication_info a ON u.username = a.username_fk " +
                    "WHERE u.role = 'Shelter' AND a.approval_status = ? AND u.accountState = 'Active'";
            cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{statusFilter});
        }

        if (cursor != null && cursor.moveToFirst()) {
            recyclerView.setVisibility(View.VISIBLE);
            NoDTA.setVisibility(View.GONE);
            int count = cursor.getCount();

            shelterUsernames = new String[count];
            shelterFullname = new String[count];
            shelterLocations = new String[count];
            shelterLicenses = new String[count];
            shelterStatus = new String[count];
            shelterMobile = new String[count];

            int i = 0;
            do {
                shelterUsernames[i] = cursor.getString(0);
                shelterFullname[i] = cursor.getString(1);
                shelterLocations[i] = cursor.getString(2);
                shelterLicenses[i] = cursor.getString(3);
                shelterStatus[i] = isBlockedTab ? "Blocked" : cursor.getString(4);
                shelterMobile[i] = cursor.getString(5);
                i++;
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            recyclerView.setVisibility(View.GONE);
            NoDTA.setVisibility(View.VISIBLE);

            // Empty arrays initialization to prevent Adapter null pointer issues
            shelterUsernames = new String[0];
            shelterFullname = new String[0];
            shelterLocations = new String[0];
            shelterLicenses = new String[0];
            shelterStatus = new String[0];
            shelterMobile = new String[0];
        }
        dbHelper.close();
    }

    private void setAdapter(boolean isBlocked) {
        SeeSheltersAdopters adapter = new SeeSheltersAdopters(
                shelterUsernames, shelterLocations, shelterLicenses, shelterStatus, shelterFullname, shelterMobile, getContext());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void updateUI(Button selectedBtn) {
        Approved.setBackgroundColor(getResources().getColor(R.color.white));
        Requested.setBackgroundColor(getResources().getColor(R.color.white));
        btnBlocked.setBackgroundColor(getResources().getColor(R.color.white));

        selectedBtn.setBackgroundColor(getResources().getColor(R.color.blue));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // SMS Permission handled here
        }
    }
}