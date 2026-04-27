package com.example.petpalsapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class DraftReelsAdapter extends RecyclerView.Adapter<DraftReelsAdapter.DraftViewHolder> {

    Context context;
    ArrayList<ReelModel> draftList;
    String username;
    AppDBHelper db;

    public DraftReelsAdapter(Context context, ArrayList<ReelModel> draftList, String username, AppDBHelper db) {
        this.context = context;
        this.draftList = draftList;
        this.username = username;
        this.db = db;
    }

    @NonNull
    @Override
    public DraftViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_item_draft_reels, parent, false);
        return new DraftViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DraftViewHolder holder, int position) {
        ReelModel reel = draftList.get(position);

        holder.txtCaption.setText(reel.getCaption());

        holder.itemView.setOnClickListener(v -> {
            DraftReelDialog dialog = new DraftReelDialog(reel.getId(), reel.getVideoPath(), db, username, () -> {
                // On Delete callback
                draftList.remove(position);
                notifyItemRemoved(position);
            });
            dialog.show(((ReelsDashboard) context).getSupportFragmentManager(), "DraftReelDialog");
        });
    }

    @Override
    public int getItemCount() {
        return draftList.size();
    }

    static class DraftViewHolder extends RecyclerView.ViewHolder {
        TextView txtCaption;
        VideoView videoView;

        public DraftViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCaption = itemView.findViewById(R.id.txtCaption);
            videoView = itemView.findViewById(R.id.videoView);
        }
    }
}
