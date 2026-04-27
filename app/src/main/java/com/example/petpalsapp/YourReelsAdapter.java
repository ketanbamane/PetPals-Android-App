package com.example.petpalsapp;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class YourReelsAdapter
        extends RecyclerView.Adapter<YourReelsAdapter.Holder> {

    Context context;
    Cursor cursor;
    AppDBHelper db;

    public YourReelsAdapter(Context context, Cursor cursor, AppDBHelper db) {
        this.context = context;
        this.cursor = cursor;
        this.db = db;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.recyclerview_item_yourreels, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {

        if (!cursor.moveToPosition(pos)) return;

        int reelId = cursor.getInt(0);
        String videoPath = cursor.getString(1);
        String caption = cursor.getString(2);
        String status = cursor.getString(3);

        // video
        h.videoView.setVideoPath(videoPath);
        h.videoView.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            mp.setVolume(0f, 0f);
        });
        h.videoView.start();

        // click → dialog
        h.itemView.setOnClickListener(v -> {
            ReelActionDialog dialog =
                    new ReelActionDialog(reelId, videoPath, db, this);
            dialog.show(
                    ((ReelsDashboard) context)
                            .getSupportFragmentManager(),
                    "ReelDialog"
            );
        });
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    public void refresh() {
        cursor = db.getMyReels(cursor.getString(
                cursor.getColumnIndexOrThrow("postedBy")
        ));
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        VideoView videoView;
        Holder(View v) {
            super(v);
            videoView = v.findViewById(R.id.videoView);
        }
    }
}
