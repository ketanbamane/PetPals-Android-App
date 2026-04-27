package com.example.petpalsapp;

import android.content.Context;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class DraftPostAdapter extends RecyclerView.Adapter<DraftPostAdapter.Holder> {

    Context context;
    Cursor cursor;
    String loggedUsername;
    AppDBHelper db;

    public DraftPostAdapter(Context context, Cursor cursor, String loggedUsername) {
        this.context = context;
        this.cursor = cursor;
        this.loggedUsername = loggedUsername;
        db = new AppDBHelper(context);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.recyclerview_draft_post_item, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        cursor.moveToPosition(position);

        int postId = cursor.getInt(0);
        String content = cursor.getString(1);
        byte[] image = cursor.getBlob(2);

        h.txtContent.setText(content);

        if (image != null) {
            h.imgPost.setImageBitmap(
                    BitmapFactory.decodeByteArray(image, 0, image.length));
            h.imgPost.setVisibility(View.VISIBLE);
        } else {
            h.imgPost.setVisibility(View.GONE);
        }

        h.btnPost.setOnClickListener(v -> {
            db.updatePostStatus(postId, "POSTED");
            refresh();
        });
    }

    private void refresh() {
        Cursor newCursor = db.getDraftPosts(loggedUsername);
        cursor.close();
        cursor = newCursor;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView txtContent;
        ImageView imgPost;
        Button btnPost;

        Holder(@NonNull View itemView) {
            super(itemView);
            txtContent = itemView.findViewById(R.id.txtDraftContent);
            imgPost = itemView.findViewById(R.id.imgDraftPost);
            btnPost = itemView.findViewById(R.id.btnPostDraft);
        }
    }
}
