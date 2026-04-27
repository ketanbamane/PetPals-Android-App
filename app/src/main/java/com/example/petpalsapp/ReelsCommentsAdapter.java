package com.example.petpalsapp;

import android.app.AlertDialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReelsCommentsAdapter extends RecyclerView.Adapter<ReelsCommentsAdapter.CommentViewHolder> {

    Context context;
    ArrayList<CommentModel> commentsList;
    String loggedusername;

    public ReelsCommentsAdapter(Context context, Cursor cursor, String loggedusername) {
        this.context = context;
        this.commentsList = new ArrayList<>();
        this.loggedusername = (loggedusername != null) ? loggedusername : "Guest";
        loadFromCursor(cursor);
    }

    private void loadFromCursor(Cursor cursor) {
        commentsList.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                // Table: reel_comments | Columns: id, username, commentText
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow("commentText"));
                commentsList.add(new CommentModel(id, username, comment));
            }
            cursor.close();
        }
    }

    public void updateComments(Cursor cursor) {
        loadFromCursor(cursor);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_reel_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommentModel comment = commentsList.get(position);

        holder.txtUsername.setText(comment.getUsername());
        holder.txtComment.setText(comment.getCommentText());

        // --- LONG PRESS TO DELETE ---
        holder.itemView.setOnLongClickListener(v -> {
            // Fakt swatahchi comment delete karta yetil
            if (comment.getUsername().equals(loggedusername)) {

                new AlertDialog.Builder(context)
                        .setTitle("Delete Comment")
                        .setMessage("Are you sure you want to delete this comment?")
                        .setPositiveButton("Delete", (dialog, which) -> {

                            // 1. Database madhun delete kara
                            AppDBHelper dbHelper = new AppDBHelper(context);
                            SQLiteDatabase db = dbHelper.getWritableDatabase();

                            // Table name: reel_comments
                            int result = db.delete("reel_comments", "id = ?", new String[]{String.valueOf(comment.getId())});
                            db.close();

                            if (result > 0) {
                                // 2. ArrayList madhun remove kara (Instant UI Update)
                                int currentPos = holder.getAdapterPosition();
                                if (currentPos != RecyclerView.NO_POSITION) {
                                    commentsList.remove(currentPos);
                                    notifyItemRemoved(currentPos);
                                    notifyItemRangeChanged(currentPos, commentsList.size());
                                    Toast.makeText(context, "Comment deleted", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return (commentsList != null) ? commentsList.size() : 0;
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView txtUsername, txtComment;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            txtUsername = itemView.findViewById(R.id.txtCommentUsername);
            txtComment = itemView.findViewById(R.id.txtCommentText);
        }
    }
}