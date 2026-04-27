package com.example.petpalsapp;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.VideoView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class CreateReels extends Fragment {

    private static final int PICK_VIDEO = 101;
    private static final long MAX_VIDEO_DURATION_MS = 300000; // 1 Minute limit

    VideoView videoPreview;
    EditText edtCaption;
    Button btnPickVideo, btnPost, btnDraft;

    Uri selectedVideoUri;
    String loggedUsername = "Guest";
    AppDBHelper db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_create_reels, container, false);

        videoPreview = v.findViewById(R.id.videoPreview);
        edtCaption = v.findViewById(R.id.edtCaption);
        btnPickVideo = v.findViewById(R.id.btnPickVideo);
        btnPost = v.findViewById(R.id.btnPost);
        btnDraft = v.findViewById(R.id.btnDraft);

        db = new AppDBHelper(getContext());

        if (getArguments() != null) {
            loggedUsername = getArguments().getString("username");
        }

        // Black screen fix sathi
        videoPreview.setZOrderOnTop(true);

        // Play/Pause logic
        videoPreview.setOnClickListener(v1 -> {
            if (videoPreview.isPlaying()) {
                videoPreview.pause();
            } else {
                videoPreview.start();
            }
        });

        btnPickVideo.setOnClickListener(v1 -> openGallery());
        btnPost.setOnClickListener(v1 -> saveReel("POSTED"));
        btnDraft.setOnClickListener(v1 -> saveReel("DRAFT"));

        return v;
    }

    private void openGallery() {
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType("video/*");
        startActivityForResult(i, PICK_VIDEO);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_VIDEO && resultCode == Activity.RESULT_OK && data != null) {
            Uri tempUri = data.getData();

            if (tempUri != null) {
                // 1 Minute Check
                if (checkVideoDuration(tempUri)) {
                    selectedVideoUri = tempUri;
                    videoPreview.setVideoURI(selectedVideoUri);

                    videoPreview.setOnPreparedListener(mp -> {
                        mp.setLooping(true);
                        mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT);
                        videoPreview.start();
                    });
                } else {
                    Toast.makeText(getContext(), "Please select a video under 1 minute!", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    private boolean checkVideoDuration(Uri uri) {
        try {
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            retriever.setDataSource(getContext(), uri);
            String time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            long duration = Long.parseLong(time);
            retriever.release();
            return duration <= MAX_VIDEO_DURATION_MS;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveReel(String status) {
        if (selectedVideoUri == null) {
            Toast.makeText(getContext(), "Select video first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // 1️⃣ Tuzya ReelUtils folder madhe save karne
            File reelsDir = ReelUtils.getReelsFolder(getContext());
            File videoFile = new File(reelsDir, "reel_" + System.currentTimeMillis() + ".mp4");

            InputStream in = getContext().getContentResolver().openInputStream(selectedVideoUri);
            FileOutputStream out = new FileOutputStream(videoFile);

            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            in.close();
            out.close();

            // 2️⃣ Database madhe absolute path save karne
            db.insertReel(
                    videoFile.getAbsolutePath(),
                    edtCaption.getText().toString().trim(),
                    loggedUsername,
                    status
            );

            Toast.makeText(getContext(), status.equals("POSTED") ? "Reel Posted" : "Saved as Draft", Toast.LENGTH_SHORT).show();

            // Reset UI
            edtCaption.setText("");
            videoPreview.stopPlayback();
            selectedVideoUri = null;

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error saving reel", Toast.LENGTH_SHORT).show();
        }
    }
}