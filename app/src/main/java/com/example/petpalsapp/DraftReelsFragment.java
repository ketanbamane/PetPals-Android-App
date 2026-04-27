package com.example.petpalsapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import android.database.Cursor;
import android.widget.LinearLayout;

import java.util.ArrayList;

public class DraftReelsFragment extends Fragment {

    RecyclerView recyclerView;
    AppDBHelper db;
    ArrayList<ReelModel> draftList;
    DraftReelsAdapter adapter;
    String loggedUsername;
    LinearLayout noDATA;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_draft_reels, container, false);

        loggedUsername = "Guest";
        if (getArguments() != null) {
            loggedUsername = getArguments().getString("username", "Guest");
        }

        noDATA = view.findViewById(R.id.noData);

        recyclerView = view.findViewById(R.id.recyclerDraftReels);
        StaggeredGridLayoutManager layoutManager =
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        db = new AppDBHelper(getContext());
        draftList = new ArrayList<>();

        fetchDraftReels();

        return view;
    }

    private void fetchDraftReels() {
        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT id, videoPath, caption FROM reels WHERE postedBy=? AND status='DRAFT' ORDER BY id DESC",
                new String[]{loggedUsername}
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String videoPath = cursor.getString(cursor.getColumnIndexOrThrow("videoPath"));
                String caption = cursor.getString(cursor.getColumnIndexOrThrow("caption"));

                draftList.add(new ReelModel(id, videoPath, caption, loggedUsername));
            }
            cursor.close();
        }

        if (cursor.getCount()==0){
            recyclerView.setVisibility(View.GONE);
            noDATA.setVisibility(View.VISIBLE);
        }



        adapter = new DraftReelsAdapter(getContext(), draftList, loggedUsername, db);
        recyclerView.setAdapter(adapter);
    }
}
