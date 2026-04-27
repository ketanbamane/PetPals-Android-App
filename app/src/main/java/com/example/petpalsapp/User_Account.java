package com.example.petpalsapp;

import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;

import de.hdodenhof.circleimageview.CircleImageView;

public class User_Account extends Fragment {
String Logedusername,LogedUserRole;
FloatingActionButton btnSetting;
CircleImageView dp;
TextView t1;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view= inflater.inflate(R.layout.fragment_user__account, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            LogedUserRole=getArguments().getString("userRole");
        }
        t1=view.findViewById(R.id.txtusername);
        t1.setText(Logedusername);

        dp=view.findViewById(R.id.proImg);

        AppDBHelper DB = new AppDBHelper(getContext());
        Cursor userData = DB.fetchUserData(Logedusername);

        if (userData.getCount() == 0) {
//            CustomDailogBoxClass.showMessage(getContext(), "Failed to get data");
        } else {
            while (userData.moveToNext()) {


                byte[] imageBytes = userData.getBlob(6);

                if (imageBytes != null && imageBytes.length > 0) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    Uri imageUri = saveBitmapAndGetUri(bitmap);
                    dp.setImageURI(imageUri);

                } else {
                    dp.setImageResource(R.drawable.gallery);
                }
            }
        }
        userData.close();


        btnSetting=view.findViewById(R.id.fb_PPsetting);
        btnSetting.setOnClickListener(view1 -> {
            Bundle bundle = new Bundle();
            bundle.putString("username", Logedusername);
            bundle.putString("userRole",LogedUserRole);

            Fragment fragment = new settingAccount();
            fragment.setArguments(bundle);

            if (LogedUserRole.equals("Shelter")){

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.shelterFrame, fragment)
                    .addToBackStack(null)
                    .commit();
            } else if (LogedUserRole.equals("Adopter")) {
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.adopterFrame, fragment)
                        .addToBackStack(null)
                        .commit();
            } else if (LogedUserRole.equals("Vet")) {
                 requireActivity().getSupportFragmentManager()
                  .beginTransaction()
                        .replace(R.id.adopterFrame, fragment)
                        .addToBackStack(null)
                        .commit();
            }

        });

        return  view;
    }
    private Uri saveBitmapAndGetUri(Bitmap bitmap) {
        try {
            File file = new File(getContext().getCacheDir(), "profile_temp.png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            return Uri.fromFile(file);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}