package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReelsFragment extends Fragment {

    RecyclerView recyclerView;
    AppDBHelper db;
    ArrayList<ReelModel> reelList;
    ReelsAdapter adapter;
    LinearLayoutManager layoutManager;
    String loggedUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reels, container, false);

        loggedUsername = "Guest";
        if (getArguments() != null) {
            loggedUsername = getArguments().getString("username", "Guest");
        }

        recyclerView = view.findViewById(R.id.recyclerReels);
        layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layoutManager);

        androidx.recyclerview.widget.PagerSnapHelper snapHelper = new androidx.recyclerview.widget.PagerSnapHelper();
        snapHelper.attachToRecyclerView(recyclerView);

        db = new AppDBHelper(getContext());
        reelList = new ArrayList<>();

        fetchReels();
        setupScrollAutoPlay();

        return view;
    }

    private void fetchReels() {
        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT * FROM reels WHERE status='POSTED' ORDER BY RANDOM()", null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String videoPath = cursor.getString(cursor.getColumnIndexOrThrow("videoPath"));
                String caption = cursor.getString(cursor.getColumnIndexOrThrow("caption"));
                String postedBy = cursor.getString(cursor.getColumnIndexOrThrow("postedBy"));

                reelList.add(new ReelModel(id, videoPath, caption, postedBy));
            }
            cursor.close();
        }

        adapter = new ReelsAdapter(getContext(), reelList, loggedUsername);
        recyclerView.setAdapter(adapter);

        recyclerView.post(() -> {
            if (!reelList.isEmpty()) playVideoAtPosition(0);
        });
    }

    private void setupScrollAutoPlay() {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    int position = layoutManager.findFirstCompletelyVisibleItemPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        playVideoAtPosition(position);
                    }
                }
            }
        });
    }

    private void playVideoAtPosition(int position) {
        View view = layoutManager.findViewByPosition(position);
        if (view == null) return;

        VideoView videoView = view.findViewById(R.id.videoView);

        if (ReelsAdapter.currentVideo != null && ReelsAdapter.currentVideo != videoView) {
            ReelsAdapter.currentVideo.pause();
        }

        ReelsAdapter.currentVideo = videoView;
        videoView.start();
    }
}
