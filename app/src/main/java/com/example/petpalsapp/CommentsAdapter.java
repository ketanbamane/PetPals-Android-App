package com.example.petpalsapp;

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

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.Holder> {

    Context context;
    ArrayList<CommentModel> list;
    String loggedUsername;
    // Database madhun timing ghenyasathi list madhe cursor chi timing save karavi lagel
    ArrayList<String> timeList;

    public CommentsAdapter(Context context, Cursor cursor, String loggedUsername) {
        this.context = context;
        this.loggedUsername = loggedUsername;
        this.list = new ArrayList<>();
        this.timeList = new ArrayList<>();

        fillListFromCursor(cursor);
    }

    private void fillListFromCursor(Cursor cursor) {
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("postId"));
                String user = cursor.getString(cursor.getColumnIndexOrThrow("commentedBy"));
                String text = cursor.getString(cursor.getColumnIndexOrThrow("comment"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("timestamp")); // DB timing

                list.add(new CommentModel(id, user, text));
                timeList.add(time); // Timing separate list madhe thevli
            }
            cursor.close();
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.recyclerview_comment_item, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CommentModel model = list.get(position);
        String commentTime = timeList.get(position);

        holder.txtCommentedBy.setText(model.getUsername());
        holder.txtComment.setText(model.getCommentText());

        // Jar tula DB madhla time pahije asel tar commentTime vapar,
        // nahitar "Just now" dakhvayche asel tar direct "Just now" lihile tari chalel
        holder.txtTime.setText(commentTime);

        holder.itemView.setOnLongClickListener(v -> {
            if (model.getUsername().equals(loggedUsername)) {
                new android.app.AlertDialog.Builder(context)
                        .setTitle("Delete Comment")
                        .setMessage("Do you want to delete this comment?")
                        .setPositiveButton("Delete", (dialog, which) -> {

                            SQLiteDatabase writableDb = new AppDBHelper(context).getWritableDatabase();
                            int result = writableDb.delete("postComments", "postId = ?", new String[]{String.valueOf(model.getId())});
                            writableDb.close();

                            if (result > 0) {
                                int currentPos = holder.getAdapterPosition();
                                if (currentPos != RecyclerView.NO_POSITION) {
                                    list.remove(currentPos);
                                    timeList.remove(currentPos); // Timing pan remove kara
                                    notifyItemRemoved(currentPos);
                                    notifyItemRangeChanged(currentPos, list.size());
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
        return list.size();
    }

    public void updateComments(Cursor cursor) {
        list.clear();
        timeList.clear();
        fillListFromCursor(cursor);
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView txtCommentedBy, txtComment, txtTime;
        public Holder(@NonNull View itemView) {
            super(itemView);
            txtCommentedBy = itemView.findViewById(R.id.txtCommentedBy);
            txtComment = itemView.findViewById(R.id.txtComment);
            txtTime = itemView.findViewById(R.id.txtTime);
        }
    }
}