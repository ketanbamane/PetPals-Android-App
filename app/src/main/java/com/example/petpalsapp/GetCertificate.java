package com.example.petpalsapp;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Toast;

import com.github.dhaval2404.imagepicker.ImagePicker;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;


public class GetCertificate extends Fragment {

ImageView imageView;
CardView btnImage;

Button certify;

RadioButton rb_male,rb_femal;

EditText txtPetBreed1,txtPetName1,txtPetCoat1,txtPetOwner1,txtPetMobile1,txtPetAddress1;
Uri uri;

Bitmap bmp ,scaledBitmap,petImg,petScaled;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view= inflater.inflate(R.layout.fragment_get_certificate, container, false);

        imageView=view.findViewById(R.id.ChoosenImg);
        btnImage=view.findViewById(R.id.takeImage);


        txtPetBreed1=view.findViewById(R.id.cerpetBreed);
        txtPetName1=view.findViewById(R.id.cerpetName);
        txtPetCoat1=view.findViewById(R.id.cerpetCoat);

        txtPetOwner1=view.findViewById(R.id.cerpetOwner);
        txtPetMobile1=view.findViewById(R.id.cerpetOwnerMobile);
        txtPetAddress1=view.findViewById(R.id.cerpetAddress);

        rb_male=view.findViewById(R.id.malePet);
        rb_femal=view.findViewById(R.id.femalePet);

        btnImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ImagePicker.with(GetCertificate.this)
                        .crop(10, 10)           // ← Custom ratio: 4:3 23 18
                        .maxResultSize(1080, 1080)
                        .start();             // ← Java uses .start()230 180
            }
        });
        String mobileNumberPattern = "^[0-9]*$";

        certify=view.findViewById(R.id.makeCertify);

        certify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String Gender="";
                if(rb_male.isChecked()){
                    Gender="Male";
                }else if(rb_femal.isChecked()){
                    Gender="Female";
                }else{
                    Gender="Unknown";
                }

                if(txtPetName1.getText().toString().trim().isEmpty()){
                    CustomDailogBoxClass.showMessage(getContext(),"Enter Pet Name");
                } else if (txtPetBreed1.getText().toString().trim().isEmpty()) {
                    CustomDailogBoxClass.showMessage(getContext(),"Enter pet Breed");
                }else if(txtPetCoat1.getText().toString().trim().isEmpty()){
                    CustomDailogBoxClass.showMessage(getContext(),"Enter pet Coat");
                } else if (Gender.equals("Unknown")) {
                    CustomDailogBoxClass.showMessage(getContext(),"Please select  gender of Pet");
                } else if (txtPetOwner1.getText().toString().trim().isEmpty()) {
                    CustomDailogBoxClass.showMessage(getContext(),"Enter owner of Pet");
                } else if (txtPetMobile1.getText().toString().trim().isEmpty()) {
                    CustomDailogBoxClass.showMessage(getContext(),"Enter owners mobile number");
                } else if (!txtPetMobile1.getText().toString().matches(mobileNumberPattern)) {
                    CustomDailogBoxClass.showMessage(getContext(),"Please enter valid mobile number");
                }else{
                    generateLicense();
                }
            }
        });
        return  view;

    }
    public String getUniqueId(String prefix) {
        return prefix + System.nanoTime();

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            uri = data.getData();
            imageView.setImageURI(uri);

        } else if (resultCode == ImagePicker.RESULT_ERROR) {

        } else {

        }
    }

    public void generateLicense(){
        if (uri == null) {
            Toast.makeText(requireContext(), "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }
        String licenseNo = getUniqueId("L");

        String BreedString=txtPetBreed1.getText().toString();
        String NameString=txtPetName1.getText().toString();
        String CoatString=txtPetCoat1.getText().toString();
        String GenderString="";
        String OwnerString=txtPetOwner1.getText().toString();
        String MobileString=txtPetMobile1.getText().toString();
        String AddressString=txtPetAddress1.getText().toString();

        if(rb_male.isChecked()){
            GenderString="Male";
        }else if(rb_femal.isChecked()){
            GenderString="Female";
        }else{
            GenderString="Unknown";
        }


        String[] petInfo=new String[]{NameString,licenseNo,BreedString,CoatString,GenderString};
        String[] ownerInfo=new String[]{OwnerString,MobileString,AddressString};

        bmp = BitmapFactory.decodeResource(getResources(),R.drawable.adoptionlicenses);
        scaledBitmap=Bitmap.createScaledBitmap(bmp,595,400,false);

         petImg = null;
        try {
            petImg = BitmapFactory.decodeStream(
                    requireContext().getContentResolver().openInputStream(uri)
            );
            petScaled = Bitmap.createScaledBitmap(petImg, 230, 180, false);
        } catch (Exception e) {
            e.printStackTrace();
           CustomDailogBoxClass.showMessage(getContext(),"Failed to Load Image");
        }


        // PDF

        PdfDocument mypdfDocument = new PdfDocument();

        Paint myPaint = new Paint();

        PdfDocument.PageInfo myPageInfo1 = new PdfDocument.PageInfo.Builder(595, 400, 1).create();
        PdfDocument.Page myPage1 = mypdfDocument.startPage(myPageInfo1);

        Canvas canvas = myPage1.getCanvas();

        canvas.drawBitmap(scaledBitmap,0,0,myPaint);
        canvas.drawBitmap(petScaled,347,99,myPaint);

        int startXPosition=100;
        int startYPosition=120;

        for(int i=0;i<5;i++)
        {
            canvas.drawText(petInfo[i],startXPosition,startYPosition,myPaint);
            startYPosition+=32;
        }
        for(int i=0;i<3;i++){
            canvas.drawText(ownerInfo[i],startXPosition-90,startYPosition+32,myPaint);
            startYPosition+=20;
        }

        mypdfDocument.finishPage(myPage1);

        String fileName = "PetLicense_" + licenseNo + ".pdf";
        File file = new File(requireContext().getExternalFilesDir(null), fileName);

        try {
            mypdfDocument.writeTo(new FileOutputStream(file));
            mypdfDocument.close();

            txtPetName1.setText("");
            txtPetBreed1.setText("");
            txtPetCoat1.setText("");
            rb_male.setChecked(false);
            rb_femal.setChecked(false);
            txtPetOwner1.setText("");
            txtPetMobile1.setText("");
            txtPetAddress1.setText("");
            imageView.setImageURI(null);
            uri = null;

      //open opdf
            Uri pdfUri = FileProvider.getUriForFile(
                    requireContext(),
                    "com.example.petpalsapp.fileprovider",
                    file
            );
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (Exception e) {
                CustomDailogBoxClass.showMessage(requireContext(),
                        "PDF saved! Open from Files app.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            CustomDailogBoxClass.showMessage(requireContext(), "Failed to save PDF");
        }
    }
}



