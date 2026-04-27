package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

public class YourReelsFragment extends Fragment {

    RecyclerView recyclerView;
    AppDBHelper db;
    String loggedUser;
    LinearLayout noDATA;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_your_reels, container, false);

        loggedUser = getArguments().getString("username");

        recyclerView = v.findViewById(R.id.recyclerYourReels);
        noDATA=v.findViewById(R.id.noData);

        recyclerView.setLayoutManager(
                new StaggeredGridLayoutManager(4, StaggeredGridLayoutManager.VERTICAL)
        );

        db = new AppDBHelper(getContext());

        Cursor cursor = db.getMyReels(loggedUser);
        if (cursor.getCount() == 0){
            recyclerView.setVisibility(View.GONE);
            noDATA.setVisibility(View.VISIBLE);

        }
        recyclerView.setAdapter(new YourReelsAdapter(getContext(), cursor, db));

        return v;
    }
}
