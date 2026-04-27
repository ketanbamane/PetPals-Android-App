package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class  AdoptionRequestsByAdopter extends Fragment implements RefreshListener {

    String Logedusername;
    RecyclerView recyclerView;


    String[] petId = {};
    String[] petName = {};
    String[] petAge = {};
    String[] petBreed = {};
    byte[][] petImage = {};

    String[] requestId = {};
    String[] requestStatus = {};
    String[] paymentStatus = {};
    String[] transactionId = {};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_adoption__requests, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        recyclerView = view.findViewById(R.id.adoptionRequestList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        fetchAndStorePets();
        refreshList();

        return view;
    }

    private void fetchAndStorePets() {
        AppDBHelper dbHelper = new AppDBHelper(getContext());

        String query = "SELECT p.id, p.petName, p.petBreed, p.petAge, p.Image, " +
                "r.request_id, r.request_status, r.payment_status, r.transaction_id " +
                "FROM AdoptionRequests r " +
                "JOIN petListData p ON r.pet_id_fk = p.id " +
                "WHERE r.adopter_username_fk = ?";

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{Logedusername});

        if (cursor.moveToFirst()) {
            int count = cursor.getCount();


            petId = new String[count];
            petImage = new byte[count][];
            petName = new String[count];
            petBreed = new String[count];
            petAge = new String[count];

            requestId = new String[count];
            requestStatus = new String[count];
            paymentStatus = new String[count];
            transactionId = new String[count];

            int i = 0;
            do {

                petId[i] = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                petName[i] = cursor.getString(cursor.getColumnIndexOrThrow("petName"));
                petBreed[i] = cursor.getString(cursor.getColumnIndexOrThrow("petBreed"));
                petAge[i] = cursor.getString(cursor.getColumnIndexOrThrow("petAge"));
                petImage[i] = cursor.getBlob(cursor.getColumnIndexOrThrow("Image"));


                requestId[i] = cursor.getString(cursor.getColumnIndexOrThrow("request_id"));
                requestStatus[i] = cursor.getString(cursor.getColumnIndexOrThrow("request_status"));
                paymentStatus[i] = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));
                transactionId[i] = cursor.getString(cursor.getColumnIndexOrThrow("transaction_id"));

                i++;
            } while (cursor.moveToNext());
        } else {

            petId = new String[0];

        }

        cursor.close();
        dbHelper.close();
    }

    public void refreshList() {

        MyAdopterAdoptionRequestuser adapter = new MyAdopterAdoptionRequestuser(
                petId, petImage, petName, petAge, petBreed,
                requestId, requestStatus, paymentStatus, transactionId,
                getContext()
        );

        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onRefresh() {
        fetchAndStorePets();
        refreshList();
    }
}