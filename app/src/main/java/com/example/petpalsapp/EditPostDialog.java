package com.example.petpalsapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class EditPostDialog extends DialogFragment {

    EditText edtContent;
    ImageView imgPost;
    Button btnUpdate, btnCancel;
    Uri imageUri;
    int postId;
    AppDBHelper db;

    String initialContent;
    byte[] initialImage;

    private OnPostUpdatedListener listener;

    // Constructor
    public EditPostDialog(int postId, String content, byte[] postImage) {
        this.postId = postId;
        this.initialContent = content;
        this.initialImage = postImage;
    }

    // Listener interface
    public interface OnPostUpdatedListener {
        void onPostUpdated();
    }

    public void setOnPostUpdatedListener(OnPostUpdatedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_edit_post_dialog, container, false);

        edtContent = view.findViewById(R.id.edtEditContent);
        imgPost = view.findViewById(R.id.imgEditPost);
        btnUpdate = view.findViewById(R.id.btnUpdatePost);
        btnCancel = view.findViewById(R.id.btnCancelPost);

        db = new AppDBHelper(getContext());

        edtContent.setText(initialContent);

        if (initialImage != null) {
            Bitmap bmp = BitmapFactory.decodeByteArray(initialImage, 0, initialImage.length);
            imgPost.setImageBitmap(bmp);
        }

        btnCancel.setOnClickListener(v -> dismiss());

        btnUpdate.setOnClickListener(v -> {
            String newContent = edtContent.getText().toString().trim();
            if (newContent.isEmpty()) return;

            db.updatePost(postId, newContent, imageUri);

            if (listener != null) listener.onPostUpdated(); // notify adapter
            dismiss();
        });

        return view;
    }
}
