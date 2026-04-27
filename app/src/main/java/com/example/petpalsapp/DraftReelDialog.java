package com.example.petpalsapp;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

public class DraftReelDialog extends DialogFragment {

    int reelId;
    String videoPath;
    AppDBHelper db;
    String username;
    Runnable onDeleteCallback;

    public DraftReelDialog(int reelId, String videoPath, AppDBHelper db, String username, Runnable onDeleteCallback) {
        this.reelId = reelId;
        this.videoPath = videoPath;
        this.db = db;
        this.username = username;
        this.onDeleteCallback = onDeleteCallback;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.fragment_draft_reel_dialog);
        dialog.getWindow().setLayout(
                (int)(getResources().getDisplayMetrics().widthPixels*0.95),
                (int)(getResources().getDisplayMetrics().heightPixels*0.7)
        );

        VideoView videoView = dialog.findViewById(R.id.videoView);
        Button btnDelete = dialog.findViewById(R.id.btnDelete);
        Button btnPost = dialog.findViewById(R.id.btnDraft);

        videoView.setVideoPath(videoPath);
        videoView.setOnPreparedListener(mp -> mp.setLooping(true));
        videoView.start();

        btnDelete.setOnClickListener(v -> {
            db.deleteReel(reelId);
            if (onDeleteCallback != null) onDeleteCallback.run();
            dialog.dismiss();
        });

        btnPost.setOnClickListener(v -> {
            db.updateReelStatus(reelId, "POSTED");
            dialog.dismiss();
        });
        return dialog;
    }
}
