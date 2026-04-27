package com.example.petpalsapp;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

public class SearchVet extends Fragment {

    String Logedusername;
    RecyclerView recyclerView;

    CardView surgenCard, pathologistCard, ophthalmologistCard,
            dermatologistCard, xrayCard, dailyCheckupCard;

    AppDBHelper dbHelper;
    String[] selectedSpecialist = {"Companion Animal"};

    String[] drName = {};
    String[] location = {};
    String[] close = {};
    String[] open = {};
    String[] specialist = {};
    String[] clinic = {};
    String[] vetName = {};
    byte[][] image = {};

    EditText searchVets;

    String currentSearchText = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_search_vet, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        dbHelper = new AppDBHelper(getContext());

        recyclerView = view.findViewById(R.id.vetd_RCV);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        surgenCard = view.findViewById(R.id.surgenCard);
        pathologistCard = view.findViewById(R.id.pathologistCard);
        ophthalmologistCard = view.findViewById(R.id.ophthalmologistCard);
        dermatologistCard = view.findViewById(R.id.dermatologistCard);
        xrayCard = view.findViewById(R.id.xrayCard);
        dailyCheckupCard = view.findViewById(R.id.dailyCheckupCard);

        searchVets = view.findViewById(R.id.serachVet);

        // 🔥 SEARCH IMPLEMENTATION
        searchVets.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchText = s.toString().trim();
                onRefresh();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        onRefresh();

        surgenCard.setOnClickListener(v -> {
            selectCard(surgenCard);
            selectedSpecialist = new String[]{"Animal Surgeon"};
            onRefresh();
        });

        pathologistCard.setOnClickListener(v -> {
            selectCard(pathologistCard);
            selectedSpecialist = new String[]{"Pathologist"};
            onRefresh();
        });

        ophthalmologistCard.setOnClickListener(v -> {
            selectCard(ophthalmologistCard);
            selectedSpecialist = new String[]{"Ophthalmology"};
            onRefresh();
        });

        dermatologistCard.setOnClickListener(v -> {
            selectCard(dermatologistCard);
            selectedSpecialist = new String[]{"Dermatology"};
            onRefresh();
        });

        xrayCard.setOnClickListener(v -> {
            selectCard(xrayCard);
            selectedSpecialist = new String[]{"Radiology"};
            onRefresh();
        });

        dailyCheckupCard.setOnClickListener(v -> {
            selectCard(dailyCheckupCard);
            selectedSpecialist = new String[]{
                    "Companion Animal",
                    "Large Animal",
                    "Mixed Animal"
            };
            onRefresh();
        });
        selectCard(dailyCheckupCard);

        return view;
    }


    public void fetchVetDate() {

        Cursor cursor;

        if (currentSearchText.isEmpty()) {
            cursor = dbHelper.fetchVetWithDetailsBySpecialist(selectedSpecialist);
        } else {
            cursor = dbHelper.searchVets(currentSearchText);
        }

        if (cursor == null || cursor.getCount() == 0) {
            recyclerView.setAdapter(null);
            return;
        }

        int count = cursor.getCount();

        drName = new String[count];
        location = new String[count];
        close = new String[count];
        open = new String[count];
        specialist = new String[count];
        clinic = new String[count];
        vetName = new String[count];
        image = new byte[count][];

        int i = 0;
        while (cursor.moveToNext()) {

            image[i] = cursor.getBlob(cursor.getColumnIndexOrThrow("Image"));
            vetName[i] = cursor.getString(cursor.getColumnIndexOrThrow("vetName"));
            clinic[i] = cursor.getString(cursor.getColumnIndexOrThrow("clinicname"));
            specialist[i] = cursor.getString(cursor.getColumnIndexOrThrow("specialist"));
            open[i] = cursor.getString(cursor.getColumnIndexOrThrow("openTime"));
            close[i] = cursor.getString(cursor.getColumnIndexOrThrow("closeTime"));
            location[i] = cursor.getString(cursor.getColumnIndexOrThrow("location"));
            drName[i] = cursor.getString(cursor.getColumnIndexOrThrow("drName"));

            i++;
        }

        cursor.close();
    }

    public void refreshList() {
        SearchVetAdapter adapter = new SearchVetAdapter(
                Logedusername,image, drName, location, close, open, specialist, clinic, vetName
        );
        recyclerView.setAdapter(adapter);
    }

    public void onRefresh() {
        fetchVetDate();
        refreshList();
    }

    void selectCard(CardView selectedCard) {

        surgenCard.setCardBackgroundColor(Color.WHITE);
        pathologistCard.setCardBackgroundColor(Color.WHITE);
        ophthalmologistCard.setCardBackgroundColor(Color.WHITE);
        dermatologistCard.setCardBackgroundColor(Color.WHITE);
        xrayCard.setCardBackgroundColor(Color.WHITE);
        dailyCheckupCard.setCardBackgroundColor(Color.WHITE);

        selectedCard.setCardBackgroundColor(Color.GRAY);
    }
}
