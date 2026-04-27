package com.example.petpalsapp;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import de.hdodenhof.circleimageview.CircleImageView;

public class ViewPostAdapter extends RecyclerView.Adapter<ViewPostAdapter.Holder> {

    Context context;
    Cursor cursor;
    String loggedUsername, userRole;
    AppDBHelper db;

    public ViewPostAdapter(Context context, Cursor cursor,
                           String loggedUsername, String userRole) {
        this.context = context;
        this.cursor = cursor;
        this.loggedUsername = loggedUsername;
        this.userRole = userRole;
        db = new AppDBHelper(context);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.recyclerview_post_item, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        cursor.moveToPosition(position);

        int postId = cursor.getInt(0);
        String postBy = cursor.getString(1);
        String content = cursor.getString(2);
        byte[] postImage = cursor.getBlob(3);
        byte[] vetImage = cursor.getBlob(4);

        h.txtVetName.setText(postBy);
        h.txtContent.setText(content);
        // Likes count
        int likesCount = db.getLikesCount(postId);
        h.txtLikesCount.setText(String.valueOf(likesCount));

// Like button state
        Boolean Islike=db.isPostLiked(postId, loggedUsername);
        if(Islike){
            //h.btnLike.setText("Unlike");
            h.btnLike.setImageResource( Islike? R.drawable.heart : R.drawable.like);
            h.btnLike.setColorFilter(Islike ? Color.RED : Color.GRAY);

        } else {
            h.btnLike.setImageResource(R.drawable.like);
            h.btnLike.setColorFilter(Color.GRAY);
        }

        h.btnLike.setOnClickListener(v -> {
            if(db.isPostLiked(postId, loggedUsername)){
                db.unlikePost(postId, loggedUsername);
            } else {
                db.likePost(postId, loggedUsername);
            }
            refreshPosts(); // refresh likes count
        });

// Comment button click
        h.btnComment.setOnClickListener(v -> {
            CommentsDialog dialog = new CommentsDialog(postId, loggedUsername);

            FragmentManager fm = null;
            if (context instanceof FragmentActivity) {
                fm = ((FragmentActivity) context).getSupportFragmentManager();
            }

            if (fm != null) {
                dialog.show(fm, "CommentsDialog");
            } else {
                Log.e("ViewPostAdapter", "Context is not a FragmentActivity, cannot show dialog");
            }
        });



        if (vetImage != null) {
            Bitmap b = BitmapFactory.decodeByteArray(vetImage, 0, vetImage.length);
            h.imgVetProfile.setImageBitmap(b);
        }

        if (postImage != null) {
            Bitmap b = BitmapFactory.decodeByteArray(postImage, 0, postImage.length);
            h.imgPost.setImageBitmap(b);
            h.imgPost.setVisibility(View.VISIBLE);
        } else {
            h.imgPost.setVisibility(View.GONE);
        }

        // Vet actions only for own posts
        if ("Vet".equals(userRole) && loggedUsername.equals(postBy)) {
            h.layoutVetActions.setVisibility(View.VISIBLE);
        } else {
            h.layoutVetActions.setVisibility(View.GONE);
        }

        h.btnDelete.setOnClickListener(v -> {
            db.deletePost(postId);
            refreshPosts();
        });

        h.btnDraft.setOnClickListener(v -> {
            db.updatePostStatus(postId, "DRAFT");
            refreshPosts();
        });

        h.btnEdit.setOnClickListener(v -> {
            EditPostDialog dialog = new EditPostDialog(postId, content, postImage);
            dialog.setOnPostUpdatedListener(this::refreshPosts);
            dialog.show(((VeterinarianPage) context).getSupportFragmentManager(), "EditPost");
        });
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    static class Holder extends RecyclerView.ViewHolder {

        // Inside Holder class

        TextView txtLikesCount;

        ImageView btnComment,btnLike;

        TextView txtVetName, txtContent;
        CircleImageView imgVetProfile;
        ImageView imgPost;
        LinearLayout layoutVetActions;
        Button btnEdit, btnDelete, btnDraft;

        Holder(@NonNull View v) {
            super(v);
            txtVetName = v.findViewById(R.id.txtVetName);
            txtContent = v.findViewById(R.id.txtContent);
            imgVetProfile = v.findViewById(R.id.imgVetProfile);
            imgPost = v.findViewById(R.id.imgPost);
            layoutVetActions = v.findViewById(R.id.layoutVetActions);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
            btnDraft = v.findViewById(R.id.btnDraft);


            btnLike = v.findViewById(R.id.btnLike);
            btnComment = v.findViewById(R.id.btnComment);
            txtLikesCount = v.findViewById(R.id.txtLikesCount);
        }
    }

    // 🔥 refresh RecyclerView safely
    private void refreshPosts() {
        Cursor newCursor;
        if ("Vet".equals(userRole)) {
            newCursor = db.getReadableDatabase().rawQuery(
                    "SELECT p.post_id, p.postby, p.content, p.image, u.Image " +
                            "FROM post p INNER JOIN appuser u ON p.postby = u.username " +
                            "WHERE p.postby=? ORDER BY RANDOM()",
                    new String[]{loggedUsername});
        } else {
            newCursor = db.getReadableDatabase().rawQuery(
                    "SELECT p.post_id, p.postby, p.content, p.image, u.Image " +
                            "FROM post p INNER JOIN appuser u ON p.postby = u.username " +
                            "WHERE p.status='POSTED' ORDER BY p.post_id DESC",
                    null);
        }
        if (cursor != null) cursor.close();
        cursor = newCursor;
        notifyDataSetChanged();
    }
}
