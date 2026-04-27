package com.example.petpalsapp;

import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class AdoptionRequestCheck extends Fragment {

    RecyclerView recyclerView;
    String Logedusername;


    String[] petId = {};
    String[] petName = {};
    String[] petAge = {};
    String[] petBreed = {};
    byte[][] petImage = {};


    String[] requestId = {};
    String[] adopterName = {};
    String[] adopterMobile = {};
    String[] adopterEmail = {};
    String[] adopterLocation = {};
    String[] requestStatus = {};
    String[] paymentStatus = {};
    String[] transactionId = {};
    String[] shelterLocations = {};

    private final int REQUEST_SMS_CODE = 2;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_adoption_request_check, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        recyclerView = view.findViewById(R.id.adoptionRequestCheckList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        fetchAndStorePets();
        refreshList();

        FloatingActionButton btnOpenRefunds = view.findViewById(R.id.btnOpenRefunds);

        btnOpenRefunds.setOnClickListener(v -> {
            Fragment fragment = new AdopterRefundFragment(); // Tuza navin fragment
            Bundle bundle = new Bundle();
            bundle.putString("username", Logedusername);
            fragment.setArguments(bundle);

            // Frame layout ID tujhya Activity pramane check kar (adopterFrame/shelterFrame)
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.shelterFrame, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void fetchAndStorePets() {
        AppDBHelper dbHelper = new AppDBHelper(getContext());


        String query = "SELECT r.*, p.petName, p.petBreed, p.petAge, p.Image, p.location, p.id AS pID " +
                "FROM AdoptionRequests r " +
                "JOIN petListData p ON r.pet_id_fk = p.id " +
                "WHERE p.petListedBy = ? AND r.request_status != 'Rejected'";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{Logedusername});

        if (cursor.moveToFirst()) {
            int count = cursor.getCount();


            petId = new String[count];
            petImage = new byte[count][];
            petName = new String[count];
            petBreed = new String[count];
            petAge = new String[count];

            requestId = new String[count];
            adopterName = new String[count];
            adopterMobile = new String[count];
            adopterEmail = new String[count];
            adopterLocation = new String[count];
            requestStatus = new String[count];
            paymentStatus = new String[count];
            transactionId = new String[count];
            shelterLocations = new String[count];

            int i = 0;
            do {
                // From petListData
                petId[i] = cursor.getString(cursor.getColumnIndexOrThrow("pID"));
                petName[i] = cursor.getString(cursor.getColumnIndexOrThrow("petName"));
                petBreed[i] = cursor.getString(cursor.getColumnIndexOrThrow("petBreed"));
                petAge[i] = cursor.getString(cursor.getColumnIndexOrThrow("petAge"));
                petImage[i] = cursor.getBlob(cursor.getColumnIndexOrThrow("Image"));

                // From AdoptionRequests
                requestId[i] = cursor.getString(cursor.getColumnIndexOrThrow("request_id"));
                adopterName[i] = cursor.getString(cursor.getColumnIndexOrThrow("adopter_username_fk"));
                adopterEmail[i] = cursor.getString(cursor.getColumnIndexOrThrow("adopter_email"));
                adopterMobile[i] = cursor.getString(cursor.getColumnIndexOrThrow("adopter_phone"));
                adopterLocation[i] = cursor.getString(cursor.getColumnIndexOrThrow("adopter_location"));
                requestStatus[i] = cursor.getString(cursor.getColumnIndexOrThrow("request_status"));
                paymentStatus[i] = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));
                transactionId[i] = cursor.getString(cursor.getColumnIndexOrThrow("transaction_id"));
                shelterLocations[i] = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                i++;
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();
    }

    public void refreshList() {

        AdopterRequestCheckAdapter adapter = new AdopterRequestCheckAdapter(
                petId,
                petImage,
                petName,
                petAge,
                petBreed,
                requestId,
                adopterName,
                adopterMobile,
                shelterLocations,
                requestStatus,
                paymentStatus,
                transactionId,
                getContext()
        );
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Permission granted logic
        }
    }
}