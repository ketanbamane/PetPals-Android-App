package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ReelsCommentDialog extends BottomSheetDialogFragment {

    int reelId;
    String username;
    AppDBHelper db;
    ReelsCommentsAdapter adapter;

    public ReelsCommentDialog(int reelId, String username) {
        this.reelId = reelId;
        this.username = username != null ? username : "Guest";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reels_comment_dialog, container, false);

        RecyclerView rvComments = view.findViewById(R.id.recyclerViewCommentsReel);
        EditText edtComment = view.findViewById(R.id.edtCommentReel);
        Button btnSend = view.findViewById(R.id.btnSendCommentReel);

        db = new AppDBHelper(getContext());

        // Setup RecyclerView
        Cursor cursor = db.getReelComments(reelId);
        adapter = new ReelsCommentsAdapter(getContext(), cursor,username);
        rvComments.setLayoutManager(new LinearLayoutManager(getContext()));
        rvComments.setAdapter(adapter);

        // Send comment
        btnSend.setOnClickListener(v -> {
            String comment = edtComment.getText().toString().trim();
            if (!TextUtils.isEmpty(comment)) {
                db.addReelComment(reelId, username, comment);
                edtComment.setText("");
                adapter.updateComments(db.getReelComments(reelId));
                rvComments.scrollToPosition(adapter.getItemCount() - 1);
            }
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
