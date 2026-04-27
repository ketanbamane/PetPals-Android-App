package com.example.petpalsapp;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.github.dhaval2404.imagepicker.ImagePicker;


public class CreatePost extends Fragment {

    Button takeImage, postBtn, draftBtn;
    ImageView image;
    TextView txtContent;
    Uri uri;
    String Logedusername;
    AppDBHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_create_post, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        takeImage = view.findViewById(R.id.btnAddImage);
        postBtn = view.findViewById(R.id.btnPost);
        draftBtn = view.findViewById(R.id.btnSaveDraft);
        txtContent = view.findViewById(R.id.edtPostContent);
        image = view.findViewById(R.id.imgPost); // ✅ FIX
        image.setVisibility(View.GONE);

        dbHelper = new AppDBHelper(getContext());

        takeImage.setOnClickListener(v ->
                ImagePicker.with(this)
                        .crop(10, 10)
                        .maxResultSize(1080, 1080)
                        .start()
        );

        // ✅ Button listeners SHOULD be here
        postBtn.setOnClickListener(v -> savePost("POSTED"));
        draftBtn.setOnClickListener(v -> savePost("DRAFT"));

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri tempUri = data.getData();
            try {
                AnimalDetector detector = new AnimalDetector(getContext());
                if (detector.isAnimal(tempUri)) {
                    uri = tempUri;
                    image.setVisibility(View.VISIBLE);
                    image.setImageURI(uri);
                } else {
                    uri = null;
                    image.setImageResource(R.drawable.outline_add_photo_alternate_24);
                    CustomDailogBoxClass.showMessage(getContext(), "You must select an animal");
                }
            } catch (Exception e) {
                uri = null;
                e.printStackTrace();
            }
        } else {
            CustomDailogBoxClass.showMessage(getContext(), "Unable to select image");
        }
    }

    private void savePost(String status) {

        String content = txtContent.getText().toString().trim();


        if (content.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please write something");
            return;
        }

        boolean inserted = dbHelper.insertPost(
                Logedusername,
                content,
                uri,
                status
        );

        if (inserted) {
            CustomInfoMsg.showMessage(
                    getContext(),
                    status.equals("POSTED") ? "Post published" : "Saved as draft"
            );

            txtContent.setText("");
            uri = null;
            image.setVisibility(View.GONE);

        } else {
            CustomDailogBoxClass.showMessage(getContext(), "Something went wrong");
        }
    }
}
