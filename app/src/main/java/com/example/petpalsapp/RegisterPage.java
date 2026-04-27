package com.example.petpalsapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class RegisterPage extends AppCompatActivity {
    ImageView validateImg, inValidateImg;
    EditText username, password, confPassword, email, phone, licences, fullNames, locations, upiId, accountHolder;
    Spinner roleChooser;
    Button register;
    public int checkuser = 0;

    GridLayout specialistLayout;
    TextView SpecialText;

    // Layout containers for perfect visibility control
    View fullNameLay, licenseLay, locationLay, upiLay, accLay;

    CheckBox sp1, sp2, sp3, sp4, sp5, sp6, sp7, sp8;
    String locationPattern = "^[a-zA-Z0-9\\s,.]+$";


    List<String> selectedList = new ArrayList<>();
    AppDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_page);

        db = new AppDBHelper(this);

        // 1. Initialize Views
        username = findViewById(R.id.txtusername);
        password = findViewById(R.id.txtpassword);
        confPassword = findViewById(R.id.txtConfPass);
        email = findViewById(R.id.txtEmail);
        phone = findViewById(R.id.txtMobile);
        licences = findViewById(R.id.license);
        fullNames = findViewById(R.id.fullName);
        locations = findViewById(R.id.location);
        upiId = findViewById(R.id.upiId);
        accountHolder = findViewById(R.id.accountHolder);

        roleChooser = findViewById(R.id.roleChooser);
        register = findViewById(R.id.RegisterBtn);
        validateImg = findViewById(R.id.validateUname);
        inValidateImg = findViewById(R.id.inValidateUname);
        SpecialText = findViewById(R.id.txSp);
        specialistLayout = findViewById(R.id.spLayout);

        // 2. Initialize Layout Containers (For Visibility)
        fullNameLay = findViewById(R.id.fullNameLayout);
        licenseLay = findViewById(R.id.licenseLayout);
        locationLay = findViewById(R.id.locationLayout);
        upiLay = findViewById(R.id.upiLayout);
        accLay = findViewById(R.id.accHolderLayout);

        // 3. System Bars Padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 4. Checkboxes Setup
        initCheckboxes();

        // 5. Role Selection Logic
        roleChooser.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = roleChooser.getSelectedItem().toString();

                if (selected.equals("Vet")) {
                    specialistLayout.setVisibility(View.VISIBLE);
                    SpecialText.setVisibility(View.VISIBLE);
                    fullNameLay.setVisibility(View.VISIBLE);
                    licenseLay.setVisibility(View.VISIBLE);
                    locationLay.setVisibility(View.VISIBLE);
                    upiLay.setVisibility(View.GONE);
                    accLay.setVisibility(View.GONE);
                } else if (selected.equals("Shelter")) {
                    specialistLayout.setVisibility(View.GONE);
                    SpecialText.setVisibility(View.GONE);
                    fullNameLay.setVisibility(View.VISIBLE);
                    licenseLay.setVisibility(View.VISIBLE);
                    locationLay.setVisibility(View.VISIBLE);
                    upiLay.setVisibility(View.VISIBLE);
                    accLay.setVisibility(View.VISIBLE);
                } else { // Adopter
                    specialistLayout.setVisibility(View.GONE);
                    SpecialText.setVisibility(View.GONE);
                    fullNameLay.setVisibility(View.GONE);
                    licenseLay.setVisibility(View.GONE);
                    locationLay.setVisibility(View.GONE);
                    upiLay.setVisibility(View.GONE);
                    accLay.setVisibility(View.GONE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // 6. Username Listener
        username.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) { checkUsernameValid(); }
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) { }
        });

        // 7. Register Button Logic
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String emailPattern = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
                String mobileNumberPattern = "^[0-9]*$";

                String userRole = roleChooser.getSelectedItem().toString();
                String userName = username.getText().toString();
                String txtpassworsd = password.getText().toString();
                String txtConfPassword = confPassword.getText().toString();
                String txtemail = email.getText().toString();
                String txtPhone = phone.getText().toString();
                String txtLicense = licences.getText().toString().trim();

                if (!userRole.equals("Adopter") && !userRole.equals("Shelter") && !userRole.equals("Vet")) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please choose Valid USER ROLE");
                } else if (userName.equals("")) {
                    validateImg.setVisibility(View.GONE);
                    inValidateImg.setVisibility(View.VISIBLE);
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "INVALID USERNAME");
                } else if (checkuser == 1) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "USER ALREADY EXITS");
                } else if (txtpassworsd.equals("")) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PLEASE PROVIDE THE PASSWORD");
                } else if (!txtpassworsd.equals(txtConfPassword)) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PASSWORD AND CONFORM PASSWORD MUST BE SAME");
                } else if (txtemail.equals("")) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PLEASE PROVIDE VALID EMAIL");
                } else if (!txtemail.matches(emailPattern)) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PLEASE PROVIDE VALID EMAIL");
                } else if (txtPhone.equals("")) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PLEASE ENTER THE PHONE NUMBER");
                } else if (!txtPhone.matches(mobileNumberPattern) || txtPhone.length() != 10) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "PLEASE ENTER THE VALID PHONE NUMBER");
                }else if ((userRole.equals("Shelter") || userRole.equals("Vet")) && locations.getText().toString().trim().isEmpty()) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please provide Location");
                } else if ((userRole.equals("Shelter") || userRole.equals("Vet")) && !locations.getText().toString().trim().matches("^[a-zA-Z0-9\\s,.]+$")) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Location madhe fakt letters, numbers, comma ani fullstop vapra");
                } else if ((userRole.equals("Shelter") || userRole.equals("Vet")) && fullNames.getText().toString().isEmpty()) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please provide Full name");
                } else if ((userRole.equals("Shelter") || userRole.equals("Vet")) && txtLicense.isEmpty()) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please provide License Number");
                } else if (userRole.equals("Shelter") && upiId.getText().toString().isEmpty()) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please provide UPI ID");
                } else if (userRole.equals("Shelter") && accountHolder.getText().toString().isEmpty()) {
                    CustomDailogBoxClass.showMessage(RegisterPage.this, "Please provide Account Holder Name");
                } else {
                    Boolean checkInsertdata = db.insertuserdata(userName, userRole, txtpassworsd, txtemail, txtPhone);

                    if (checkInsertdata) {
                        if (userRole.equals("Vet")) {
                            String finalString = TextUtils.join(",", selectedList);
                            db.inserIntoSpecialist(userName, finalString);
                            db.insertAuthInfo(userName, txtLicense, locations.getText().toString(), fullNames.getText().toString());
                        }
                        if (userRole.equals("Shelter")) {
                            db.insertAuthInfo(userName, txtLicense, locations.getText().toString(), fullNames.getText().toString());
                            db.insertAccountDetails(userName, upiId.getText().toString(), accountHolder.getText().toString());
                        }

                        Toast.makeText(RegisterPage.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterPage.this, LoginPage.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterPage.this, "Registration Failed", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void initCheckboxes() {
        sp1 = findViewById(R.id.cb1); sp2 = findViewById(R.id.cb2);
        sp3 = findViewById(R.id.cb3); sp4 = findViewById(R.id.cb4);
        sp5 = findViewById(R.id.cb5); sp6 = findViewById(R.id.cb6);
        sp7 = findViewById(R.id.cb7); sp8 = findViewById(R.id.cb8);

        handleCheckbox(sp1, "Companion Animal");
        handleCheckbox(sp2, "Large Animal");
        handleCheckbox(sp3, "Mixed Animal");
        handleCheckbox(sp4, "Radiology");
        handleCheckbox(sp5, "Animal Surgeon");
        handleCheckbox(sp6, "Dermatology");
        handleCheckbox(sp7, "Ophthalmology");
        handleCheckbox(sp8, "Pathologist");
    }

    void checkUsernameValid() {
        String checkusername = username.getText().toString().trim();
        if (checkusername.isEmpty()) {
            validateImg.setVisibility(View.GONE);
            inValidateImg.setVisibility(View.VISIBLE);
            checkuser = 0;
            return;
        }
        if (db.checkExitsUsername(checkusername)) {
            validateImg.setVisibility(View.GONE);
            inValidateImg.setVisibility(View.VISIBLE);
            checkuser = 1;
        } else {
            validateImg.setVisibility(View.VISIBLE);
            inValidateImg.setVisibility(View.GONE);
            checkuser = 0;
        }
    }

    private void handleCheckbox(CheckBox checkBox, String value) {
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedList.contains(value)) {
                    selectedList.add(value);
                }
            } else {
                selectedList.remove(value);
            }
        });
    }
}