package com.example.petpalsapp;

import static android.app.Activity.RESULT_OK;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Random;

public class settingAccount extends Fragment {

    String Logedusername, LogedRole, oldPassword, yourOTP;
    boolean isUsernameValid = true;

    EditText tvUsername, tvPhone, tvEmail, tvOldePass, tvNewPass, tvConfirmPass, enterOTP;
    EditText tvLicenseNo, tvUPI, tvHolderName, tvLocation;
    ImageView profilePicture, ivCheckUsername;
    FloatingActionButton updatePhoto;

    LinearLayout layoutOTP, layoutInput, extraFieldsLayout;
    CardView passwordLayout;
    CheckBox chekbox;
    Button sendOTP, back, resentOTP, saveChanges;

    Uri uri;
    AppDBHelper DB;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting_account, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            LogedRole = getArguments().getString("userRole");
        }

        DB = new AppDBHelper(getContext());
        initViews(view);
        loadUserData();
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        tvUsername = view.findViewById(R.id.Setusername);
        tvPhone = view.findViewById(R.id.SetMobileNo);
        tvEmail = view.findViewById(R.id.SetEmail);
        tvOldePass = view.findViewById(R.id.SetOldPass);
        tvNewPass = view.findViewById(R.id.SetNewpass);
        tvConfirmPass = view.findViewById(R.id.Setconfpass);
        enterOTP = view.findViewById(R.id.tv_OTP);
        ivCheckUsername = view.findViewById(R.id.ivCheckUsername);

        tvLicenseNo = view.findViewById(R.id.SetLicenseNo);
        tvUPI = view.findViewById(R.id.SetUPI);
        tvHolderName = view.findViewById(R.id.SetHolderName);
        tvLocation = view.findViewById(R.id.SetLocation);

        layoutInput = view.findViewById(R.id.inputLayout);
        layoutOTP = view.findViewById(R.id.OTPLayout);
        extraFieldsLayout = view.findViewById(R.id.extraFieldsLayout);

        passwordLayout = view.findViewById(R.id.chekboxLayout);

        profilePicture = view.findViewById(R.id.ppImg);
        updatePhoto = view.findViewById(R.id.fb_proImgsetting);

        chekbox = view.findViewById(R.id.cbPassword);
        sendOTP = view.findViewById(R.id.OTPbtn);
        back = view.findViewById(R.id.btnOtpCancel);
        resentOTP = view.findViewById(R.id.btnOtpResent);
        saveChanges = view.findViewById(R.id.btnSave);

        extraFieldsLayout.setVisibility(LogedRole.equalsIgnoreCase("Adopter") ? View.GONE : View.VISIBLE);
    }

    private void loadUserData() {
        SQLiteDatabase db = DB.getReadableDatabase();
        // Database Tables pramane Join Query
        String query = "SELECT u.*, a.license_number, a.location_address, acc.upi_id, acc.account_holder " +
                "FROM appuser u " +
                "LEFT JOIN authentication_info a ON u.username = a.username_fk " +
                "LEFT JOIN AccountInfo acc ON u.username = acc.username_fk " +
                "WHERE u.username = ?";

        Cursor cursor = db.rawQuery(query, new String[]{Logedusername});

        if (cursor != null && cursor.moveToFirst()) {
            try {
                tvUsername.setText(Logedusername);
                tvEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                tvPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("mobile")));
                oldPassword = cursor.getString(cursor.getColumnIndexOrThrow("password"));

                if (!LogedRole.equalsIgnoreCase("Adopter")) {
                    tvLicenseNo.setText(cursor.getString(cursor.getColumnIndexOrThrow("license_number")));
                    tvLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow("location_address")));
                    tvUPI.setText(cursor.getString(cursor.getColumnIndexOrThrow("upi_id")));
                    tvHolderName.setText(cursor.getString(cursor.getColumnIndexOrThrow("account_holder")));
                }

                byte[] img = cursor.getBlob(cursor.getColumnIndexOrThrow("Image"));
                if (img != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(img, 0, img.length);
                    profilePicture.setImageBitmap(bitmap);
                    uri = saveBitmapAndGetUri(bitmap);
                }
            } catch (Exception e) {
//                Log.e("DB_ERROR", "Error loading fields: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
    }

    private void setupListeners() {
        tvUsername.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString().trim();
                if (input.isEmpty() || input.equals(Logedusername)) {
                    ivCheckUsername.setVisibility(View.GONE);
                    isUsernameValid = true;
                } else {
                    ivCheckUsername.setVisibility(View.VISIBLE);
                    if (DB.checkExitsUsername(input)) {
                        ivCheckUsername.setImageResource(android.R.drawable.ic_delete);
                        isUsernameValid = false;
                    } else {
                        ivCheckUsername.setImageResource(android.R.drawable.checkbox_on_background);
                        isUsernameValid = true;
                    }
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        chekbox.setOnCheckedChangeListener((b, checked) -> passwordLayout.setVisibility(checked ? View.VISIBLE : View.GONE));
        updatePhoto.setOnClickListener(v -> ImagePicker.with(this).cropSquare().start());

        sendOTP.setOnClickListener(v -> {
            if (validateAllFields()) {
                layoutInput.setVisibility(View.GONE);
                layoutOTP.setVisibility(View.VISIBLE);
                generateOTP();
                sentOTPMsg(yourOTP);
            }
        });

        back.setOnClickListener(v -> {
            layoutOTP.setVisibility(View.GONE);
            layoutInput.setVisibility(View.VISIBLE);
        });

        resentOTP.setOnClickListener(v -> {
            generateOTP();
            sentOTPMsg(yourOTP);
        });

        saveChanges.setOnClickListener(v -> handleSave());
    }

    private boolean validateAllFields() {
        if (tvUsername.getText().toString().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(),"Please Enter username");
            return false;
        }
        if (tvPhone.getText().toString().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(),"Please Enter Phone Number");
            return false;
        }
        if (tvEmail.getText().toString().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(),"Please Enter Email");
            return false;
        }
        if (!isUsernameValid) {
            Toast.makeText(getContext(), "Username already taken!", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!LogedRole.equalsIgnoreCase("Adopter")) {
            if (tvLicenseNo.getText().toString().isEmpty()) {
                CustomDailogBoxClass.showMessage(getContext(),"Please Enter your License Number");
                return false;
            }
            if (tvLocation.getText().toString().isEmpty()){
                CustomDailogBoxClass.showMessage(getContext(),"Please Enter Location");
                return false;
            }
        }
        if (chekbox.isChecked()) {
            if (!tvOldePass.getText().toString().equals(oldPassword)) {
                Toast.makeText(getContext(), "Old password incorrect", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (tvNewPass.getText().toString().isEmpty() || !tvNewPass.getText().toString().equals(tvConfirmPass.getText().toString())) {
                Toast.makeText(getContext(), "New passwords mismatch", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        return true;
    }

    private void handleSave() {
        if (!enterOTP.getText().toString().equals(yourOTP)) {
            Toast.makeText(getContext(), "Incorrect OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        String newUsername = tvUsername.getText().toString().trim();
        String phone = tvPhone.getText().toString().trim();
        String email = tvEmail.getText().toString().trim();
        String pass = chekbox.isChecked() ? tvNewPass.getText().toString().trim() : oldPassword;

        SQLiteDatabase db = DB.getWritableDatabase();

        try {
            db.execSQL("PRAGMA foreign_keys = OFF;"); // Rules temporary OFF
            db.beginTransaction();

            // 1. Pahila Main Profile Update kara
            boolean mainUpdateSuccess;
            if (chekbox.isChecked()) {
                mainUpdateSuccess = DB.updateFullInfo(Logedusername, newUsername, phone, email, pass, uri);
            } else {
                mainUpdateSuccess = DB.updateHalfInfo(Logedusername, newUsername, phone, email, uri);
            }

            if (mainUpdateSuccess) {
                // 2. Jar username badalla asel, tar SAGLYA TABLES madhe update kara
                if (!Logedusername.equals(newUsername)) {

                    // --- Helper object sathi ---
                    android.content.ContentValues cvFK = new android.content.ContentValues();
                    cvFK.put("username_fk", newUsername);
                    db.update("authentication_info", cvFK, "username_fk=?", new String[]{Logedusername});
                    db.update("AccountInfo", cvFK, "username_fk=?", new String[]{Logedusername});

                    // --- Adoption Requests (v12 Table) ---
                    android.content.ContentValues cvAdoption = new android.content.ContentValues();
                    cvAdoption.put("adopter_username_fk", newUsername);
                    db.update("AdoptionRequests", cvAdoption, "adopter_username_fk=?", new String[]{Logedusername});

                    // --- Pet List (Shelter sathi) ---
                    android.content.ContentValues cvPet = new android.content.ContentValues();
                    cvPet.put("petListedBy", newUsername);
                    db.update("petListData", cvPet, "petListedBy=?", new String[]{Logedusername});

                    // --- Social Media (Posts & Reels) ---
                    android.content.ContentValues cvPost = new android.content.ContentValues();
                    cvPost.put("postby", newUsername);
                    db.update("post", cvPost, "postby=?", new String[]{Logedusername});

                    android.content.ContentValues cvReel = new android.content.ContentValues();
                    cvReel.put("postedBy", newUsername);
                    db.update("reels", cvReel, "postedBy=?", new String[]{Logedusername});

                    // --- Vet Specialist & Appointments ---
                    android.content.ContentValues cvVet = new android.content.ContentValues();
                    cvVet.put("vetName", newUsername);
                    db.update("specialist", cvVet, "vetName=?", new String[]{Logedusername});
                    db.update("appointmnet", cvVet, "vetName=?", new String[]{Logedusername});

                    android.content.ContentValues cvAppoint = new android.content.ContentValues();

                    if (LogedRole.equalsIgnoreCase("Veterinarian")) {
                        // 1. Jar Vet naav badaltoy, tar tyachya saglya appointments madhle 'vetName' update kara
                        cvAppoint.put("vetName", newUsername);
                        db.update("appointmnet", cvAppoint, "vetName=?", new String[]{Logedusername});

                        // Specialist table pan sobat update houn jail
                        android.content.ContentValues cvSpec = new android.content.ContentValues();
                        cvSpec.put("vetName", newUsername);
                        db.update("specialist", cvSpec, "vetName=?", new String[]{Logedusername});

                    } else if (LogedRole.equalsIgnoreCase("Adopter")) {
                        // 2. Jar Adopter naav badaltoy, tar tyachya appointments madhle 'patientName' update kara
                        cvAppoint.put("patientName", newUsername);
                        db.update("appointmnet", cvAppoint, "patientName=?", new String[]{Logedusername});
                    }

                    // --- Likes ---
                    android.content.ContentValues cvLike = new android.content.ContentValues();
                    cvLike.put("likedBy", newUsername);
                    db.update("likedPost", cvLike, "likedBy=?", new String[]{Logedusername});

                    db.setTransactionSuccessful(); // Database kam pakka jhala

                    if (getActivity() != null) {
                        if (getActivity() instanceof AdopterPage) {
                            ((AdopterPage) getActivity()).updateActivityUsername(newUsername);
                        }
                        else if (getActivity() instanceof SheltersPage) {

                            ((SheltersPage) getActivity()).updateActivityUsername(newUsername);
                        }
                        else if (getActivity() instanceof VeterinarianPage) {

                            ((VeterinarianPage) getActivity()).updateActivityUsername(newUsername);
                        }
                    }

                    Toast.makeText(getContext(), "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();

                    openUserAccount(newUsername);


                }

                // 3. Professional details (License/Location) jar ashtil tar
                if (!LogedRole.equalsIgnoreCase("Adopter")) {
                    android.content.ContentValues cvAuth = new android.content.ContentValues();
                    cvAuth.put("license_number", tvLicenseNo.getText().toString());
                    cvAuth.put("location_address", tvLocation.getText().toString());
                    db.update("authentication_info", cvAuth, "username_fk=?", new String[]{newUsername});

                    android.content.ContentValues cvAcc = new android.content.ContentValues();
                    cvAcc.put("upi_id", tvUPI.getText().toString());
                    cvAcc.put("account_holder", tvHolderName.getText().toString());
                    db.update("AccountInfo", cvAcc, "username_fk=?", new String[]{newUsername});
                }

                db.setTransactionSuccessful();
                Toast.makeText(getContext(), "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();

                // Session username update kara
                Logedusername = newUsername;
                openUserAccount(newUsername);
            }

        } catch (Exception e) {
//            Log.e("UPDATE_ERROR", "Error: " + e.getMessage());
//            Toast.makeText(getContext(), "System Error!", Toast.LENGTH_SHORT).show();
        } finally {
            db.endTransaction();
            db.execSQL("PRAGMA foreign_keys = ON;"); // Rules ON kara
        }
    }

    private void openUserAccount(String user) {
        Fragment fragment = new User_Account();
        Bundle b = new Bundle();
        b.putString("username", user);
        b.putString("userRole", LogedRole);
        fragment.setArguments(b);
        int containerId = LogedRole.equalsIgnoreCase("Shelter") ? R.id.shelterFrame : R.id.adopterFrame;
        requireActivity().getSupportFragmentManager().beginTransaction().replace(containerId, fragment).commit();
    }

    private void generateOTP() {
        yourOTP = String.valueOf(1000 + new Random().nextInt(9000));
        //Toast.makeText(getContext(), "OTP Sent: " + yourOTP, Toast.LENGTH_LONG).show();
    }

    private void sentOTPMsg(String OTP) {
        try {
            SmsManager.getDefault().sendTextMessage(tvPhone.getText().toString(), null, "Your OTP is: " + OTP, null, null);
        } catch (Exception e) { Log.e("SMS_ERROR", e.getMessage()); }
    }

    private Uri saveBitmapAndGetUri(Bitmap bitmap) {
        try {
            File file = new File(requireContext().getCacheDir(), "temp_profile.png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            return Uri.fromFile(file);
        } catch (Exception e) { return null; }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            uri = data.getData();
            profilePicture.setImageURI(uri);
        }
    }
}