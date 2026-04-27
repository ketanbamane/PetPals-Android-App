package com.example.petpalsapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class ForgotPasswordPage extends AppCompatActivity {
    Button Submit, Resend, sendOtp;
    EditText edtOtp, edtEmail, edtUsername, edtNewPass, edtConfPass;
    String yourOTP;
    private final int REQUEST_SMS_CODE = 5;
    AppDBHelper DB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        sendOtp = findViewById(R.id.sendOtpBtn);
        Resend = findViewById(R.id.ResendBtn);
        Submit = findViewById(R.id.btnSubmit);
        edtOtp = findViewById(R.id.edOtp);
        edtEmail = findViewById(R.id.edEmail);
        edtUsername = findViewById(R.id.edUsername);
        edtNewPass = findViewById(R.id.newPass);
        edtConfPass = findViewById(R.id.confPass);

        DB = new AppDBHelper(this);

        sendOtp.setOnClickListener(v -> {
            String username = edtUsername.getText().toString().trim();

            if (username.isEmpty()) {
                edtUsername.setError("Provide Username");
                return;
            }
            Cursor cursor = DB.fetchUserData(username);

            if (cursor != null && cursor.moveToFirst()) {

                String registeredMobile = cursor.getString(5);
                cursor.close();

                if (registeredMobile != null && !registeredMobile.isEmpty()) {
                    generateOTP();

                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                            == PackageManager.PERMISSION_GRANTED) {

                        sendOTPMsg(registeredMobile, yourOTP);
                        showPasswordFields();

                        String masked = registeredMobile.replaceAll(".(?=.{4})", "*");
                        Toast.makeText(this, "OTP sent to " + masked, Toast.LENGTH_LONG).show();
                    } else {
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.SEND_SMS}, REQUEST_SMS_CODE);
                    }
                } else {
                    Toast.makeText(this, "No mobile number linked to this account", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
            }
        });


        Resend.setOnClickListener(v -> checkPermissionAndSendOTP());


        Submit.setOnClickListener(v -> {
            if (validateFinalInputs()) {
                boolean isUpdated = DB.updatePassword(edtUsername.getText().toString().trim(), edtNewPass.getText().toString().trim());
                if (isUpdated) {
                    Toast.makeText(this, "Password Updated Successfully!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ForgotPasswordPage.this, LoginPage.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    private void checkPermissionAndSendOTP() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            generateOTP();
            sendOTPMsg(edtEmail.getText().toString().trim(), yourOTP);
            showPasswordFields();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQUEST_SMS_CODE);
        }
    }

    private void generateOTP() {
        yourOTP = String.valueOf(1000 + new Random().nextInt(9000));
    }

    private void sendOTPMsg(String contact, String OTP) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(contact, null, "Your PetPals OTP is " + OTP, null, null);
            Toast.makeText(this, "OTP Sent!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error sending SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showPasswordFields() {
        edtOtp.setVisibility(View.VISIBLE);
        edtNewPass.setVisibility(View.VISIBLE);
        edtConfPass.setVisibility(View.VISIBLE);
        Submit.setVisibility(View.VISIBLE);
        Resend.setVisibility(View.VISIBLE);
        sendOtp.setVisibility(View.GONE); // Hide the initial button
    }

    private boolean validateFinalInputs() {
        String otpInput = edtOtp.getText().toString().trim();
        String pass = edtNewPass.getText().toString().trim();
        String confPass = edtConfPass.getText().toString().trim();

        if (otpInput.isEmpty() || !otpInput.equals(yourOTP)) {
            edtOtp.setError("Invalid OTP");
            return false;
        }

        if (!pass.equals(confPass)) {
            edtConfPass.setError("Passwords do not match");
            return false;
        }
        return true;
    }
}