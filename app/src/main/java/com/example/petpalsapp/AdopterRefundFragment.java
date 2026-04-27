package com.example.petpalsapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class AdopterRefundFragment extends Fragment {

    private RecyclerView rvRefunds;
    private String Logedusername;
    private AppDBHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_adopter_refund, container, false);

        // 1. Get Username from Bundle
        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        rvRefunds = view.findViewById(R.id.rvRefunds);
        rvRefunds.setLayoutManager(new LinearLayoutManager(getContext()));
        dbHelper = new AppDBHelper(getContext());

        // 2. Load Data
        loadRefundHistory();

        return view;
    }

    private void loadRefundHistory() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query: Shelter la tyachya pets sathi aalelye Cancelled requests dakhva
        String query = "SELECT r.request_id as _id, r.transaction_id, r.payment_status, " +
                "p.petName, p.petPrice, r.adopter_username_fk " +
                "FROM AdoptionRequests r " +
                "JOIN petListData p ON r.pet_id_fk = p.id " +
                "WHERE p.petListedBy = ? " + // Shelter Username
                "AND r.payment_status = 'Refund Pending'";

        Cursor cursor = db.rawQuery(query, new String[]{Logedusername});

        if (cursor != null && cursor.getCount() > 0) {
            // Direct Shelter Adapter lavun taka
            RefundAdapter adapter = new RefundAdapter(getContext(), cursor);
            rvRefunds.setAdapter(adapter);
        } else {
            rvRefunds.setAdapter(null);
            Toast.makeText(getContext(), "No pending refunds to process.", Toast.LENGTH_SHORT).show();
        }
    }
}