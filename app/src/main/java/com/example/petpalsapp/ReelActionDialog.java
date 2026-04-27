package com.example.petpalsapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.VideoView;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class ReelActionDialog extends DialogFragment {

    int reelId;
    String videoPath;
    AppDBHelper db;
    YourReelsAdapter adapter;

    public ReelActionDialog(int reelId, String videoPath,
                            AppDBHelper db, YourReelsAdapter adapter) {
        this.reelId = reelId;
        this.videoPath = videoPath;
        this.db = db;
        this.adapter = adapter;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inf, ViewGroup c, Bundle b) {

        View v = inf.inflate(R.layout.fragment_reel_action_dialog, c, false);
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            // Width = match_parent, Height = wrap_content किंवा fixed
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT; // हवे असल्यास fixed px देऊ शकता, उदा: 600
            getDialog().getWindow().setLayout(width, height);
        }


        VideoView video = v.findViewById(R.id.videoView);
        Button btnDraft = v.findViewById(R.id.btnDraft);
        Button btnDelete = v.findViewById(R.id.btnDelete);

        video.setVideoPath(videoPath);
        video.setOnPreparedListener(mp -> mp.setLooping(true));
        video.start();

        btnDraft.setOnClickListener(x -> {
            db.moveReelToDraft(reelId);
            dismiss();
        });

        btnDelete.setOnClickListener(x -> {
            db.deleteReel(reelId);
            adapter.notifyDataSetChanged();
            dismiss();
        });

        return v;
    }
}
