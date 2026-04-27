package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class CommentsDialog extends BottomSheetDialogFragment {

    int postId;
    String username;

    public CommentsDialog(int postId, String username) {
        this.postId = postId;
        this.username = username;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_comments_dialog, container, false);

        RecyclerView rvComments = view.findViewById(R.id.recyclerViewComments);
        EditText edtComment = view.findViewById(R.id.edtComment);
        Button btnSend = view.findViewById(R.id.btnSendComment);

        AppDBHelper db = new AppDBHelper(getContext());

        // Set up RecyclerView
        Cursor cursor = db.getComments(postId);
        CommentsAdapter adapter = new CommentsAdapter(getContext(), cursor,username);
        rvComments.setLayoutManager(new LinearLayoutManager(getContext()));
        rvComments.setAdapter(adapter);

        // Send comment
        btnSend.setOnClickListener(v -> {
            String comment = edtComment.getText().toString().trim();
            if(!comment.isEmpty()){
                db.addComment(postId, username, comment);
                edtComment.setText("");
                adapter.updateComments(db.getComments(postId));
                rvComments.scrollToPosition(adapter.getItemCount() - 1); // scroll to latest
            }
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            // Make dialog full width
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
