package com.example.petpalsapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class ReelsAdapter extends RecyclerView.Adapter<ReelsAdapter.ReelViewHolder> {

    Context context;
    ArrayList<ReelModel> reelList;
    String currentUsername;
    AppDBHelper db;

    public static VideoView currentVideo; // Current playing video

    public ReelsAdapter(Context context, ArrayList<ReelModel> reelList, String currentUsername) {
        this.context = context;
        this.reelList = reelList;
        this.currentUsername = currentUsername != null ? currentUsername : "Guest";
        db = new AppDBHelper(context);
    }

    @NonNull
    @Override
    public ReelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.recyclerview_item, parent, false);
        return new ReelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReelViewHolder holder, int position) {

        ReelModel reel = reelList.get(position);
        if (reel == null) return; // Safety check

        // ------------------------------
        // Set texts safely
        // ------------------------------
        holder.txtUsername.setText(!TextUtils.isEmpty(reel.getPostedBy()) ? reel.getPostedBy() : "Unknown");
        holder.txtCaption.setText(!TextUtils.isEmpty(reel.getCaption()) ? reel.getCaption() : "");

        // ------------------------------
        // Null-safe like count & liked
        // ------------------------------
        int likeCount = 0;
        boolean liked = false;

        if (reel.getId() != 0) {
            liked = db.isReelLikedByUser(reel.getId(), currentUsername);

            Integer countObj = db.getLikeCount(reel.getId());
            likeCount = (countObj != null) ? countObj : 0; // null safe
        }

        reel.setLiked(liked);
        reel.setLikeCount(likeCount);

        holder.txtLikeCount.setText(String.valueOf(reel.getLikeCount()));
        holder.btnLike.setImageResource(reel.isLiked() ? R.drawable.heart : R.drawable.like);
        holder.btnLike.setColorFilter(reel.isLiked() ? Color.RED : Color.GRAY);

        // ------------------------------
        // Like button click listener
        // ------------------------------
        holder.btnLike.setOnClickListener(v -> {
            if (reel.getId() == 0) return; // Safety

            if (reel.isLiked()) {
                // Unlike
                reel.setLiked(false);
                reel.setLikeCount(Math.max(0, reel.getLikeCount() - 1));
                db.unlikeReel(reel.getId(), currentUsername);

                holder.btnLike.setImageResource(R.drawable.like);
                holder.btnLike.setColorFilter(Color.GRAY);

            } else {
                // Like
                reel.setLiked(true);
                reel.setLikeCount(reel.getLikeCount() + 1);
                db.likeReel(reel.getId(), currentUsername);

                holder.btnLike.setImageResource(R.drawable.heart);
                holder.btnLike.setColorFilter(Color.RED);
            }

            holder.txtLikeCount.setText(String.valueOf(reel.getLikeCount()));
        });

        // ------------------------------
        // Video setup null-safe
        // ------------------------------
        if (holder.videoView != null && !TextUtils.isEmpty(reel.getVideoPath())) {
            holder.videoView.setVisibility(View.VISIBLE);
            holder.videoView.setVideoPath(reel.getVideoPath());
            holder.videoView.setOnPreparedListener(mp -> mp.setLooping(true));
            holder.videoView.start();
        } else if (holder.videoView != null) {
            holder.videoView.setVisibility(View.GONE); // hide if no video
        }

        holder.btnComment.setOnClickListener(v -> {
            if (reel.getId() == 0) return; // safety

            // Open ReelsCommentDialog
            ReelsCommentDialog dialog = new ReelsCommentDialog(reel.getId(), currentUsername);
            dialog.show(((ReelsDashboard) context).getSupportFragmentManager(), "ReelComments");
        });

        if (holder.imgProfile != null) {

            byte[] imageBytes = db.getUserProfileImage(reel.getPostedBy());

            if (imageBytes != null && imageBytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        imageBytes, 0, imageBytes.length
                );
                holder.imgProfile.setImageBitmap(bitmap);
            } else {
                // Default image if null
                holder.imgProfile.setImageResource(R.drawable.gallery);
            }
        }


    }

    @Override
    public int getItemCount() {
        return (reelList != null) ? reelList.size() : 0;
    }

    // ------------------------------
    // ViewHolder class
    // ------------------------------
    static class ReelViewHolder extends RecyclerView.ViewHolder {

        VideoView videoView;
        TextView txtUsername, txtCaption, txtLikeCount;
        CircleImageView imgProfile;
        ImageView btnLike;
        ImageView btnComment; // new comment button

        public ReelViewHolder(@NonNull View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.videoView);
            txtUsername = itemView.findViewById(R.id.txtUsername);
            txtCaption = itemView.findViewById(R.id.txtCaption);
            imgProfile = itemView.findViewById(R.id.imgProfile);
            btnLike = itemView.findViewById(R.id.btnLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            btnComment = itemView.findViewById(R.id.btnComment); // bind comment button
        }
    }
}
