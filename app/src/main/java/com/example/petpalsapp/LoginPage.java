package com.example.petpalsapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class LoginPage extends AppCompatActivity {

    private static final int ALL_PERMISSIONS_CODE = 102;

    // Saglya permissions chi list
    String[] PERMISSIONS = {
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.READ_EXTERNAL_STORAGE, // Juna Android sathi
            android.Manifest.permission.POST_NOTIFICATIONS,   // Android 13+ sathi
            android.Manifest.permission.SEND_SMS               // Message sathi
    };
    private static final int NOTIFICATION_PERMISSION_CODE = 101;
    AppDBHelper db;
    EditText username, password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_page);

        createNotificationChannel();
        checkNotificationPermission();
        checkAllPermissions();
        db = new AppDBHelper(this);

        username = findViewById(R.id.txtusername);
        password = findViewById(R.id.txtpassword);

        TextView forgotPassword = findViewById(R.id.forgottxt);
        TextView newRegister = findViewById(R.id.newregtxt);
        Button login = findViewById(R.id.loginBtn);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        forgotPassword.setOnClickListener(view -> {
            startActivity(new Intent(this, ForgotPasswordPage.class));
            finish();
        });

        newRegister.setOnClickListener(view -> startActivity(new Intent(this, RegisterPage.class)));

        login.setOnClickListener(view -> {
            String u1 = username.getText().toString().trim();
            String p1 = password.getText().toString().trim();
            String state = db.getAccountState(u1);
            if (state != null && state.equalsIgnoreCase("Blocked")) {
                CustomDailogBoxClass.showMessage(this, "Your account has been blocked by Admin.");
                return;
            }

            if (u1.isEmpty() || p1.isEmpty()) {
                CustomDailogBoxClass.showMessage(this, "Please enter Username and Password");
                return;
            }

            String userRole = db.getLogin(u1, p1);

            if (userRole != null) {
                Intent intent = null;

                // Approval logic for Shelter or Vet
                if (userRole.equals("Shelter") || userRole.equals("Vet")) {
                    String status = db.getShelterStatus(u1);

                    if (status != null && status.equalsIgnoreCase("Approved")) {
                        if (userRole.equals("Shelter")) {
                            intent = new Intent(this, SheltersPage.class);
                        } else {
                            intent = new Intent(this, VeterinarianPage.class);
                        }
                    } else if (status != null && status.equalsIgnoreCase("Pending")) {
                        CustomDailogBoxClass.showMessage(this, userRole + " Approval is Pending by Admin.");
                        return;
                    } else {
                        CustomDailogBoxClass.showMessage(this, userRole + " Account Rejected or Not Verified.");
                        return;
                    }
                }
                // No approval needed for Adopter or Admin
                else if (userRole.equals("Adopter")) {
                    intent = new Intent(this, AdopterPage.class);
                }
                else if (userRole.equals("admin")) {
                    intent = new Intent(this, AdminDashBoard.class);
                }

                if (intent != null) {
                    intent.putExtra("Loginusername", u1);
                    intent.putExtra("LoginuserRole", userRole);
                    startActivity(intent);
                    finish();
                }
            } else {
                CustomDailogBoxClass.showMessage(this, "Invalid Username or Password");
            }
        });
    }

    // ================= NOTIFICATION PART (Keeping as is) =================
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("appointment_channel", "Appointment Notifications", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for appointment updates");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            } else {
                sendTestNotification();
            }
        } else {
            sendTestNotification();
        }
    }

    private void sendTestNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "appointment_channel")
                .setSmallIcon(R.mipmap.geminilogo_round) // Navin icon vapra
                .setContentTitle("PetPals")
                .setContentText("Welcome to PetPals ❤️")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(101, builder.build());
    }
    private void checkAllPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        // Check kara kontya permissions dilelya nahit
        for (String permission : PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }

        // Navin Android version sathi Photos chi permission vegli lagte
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_IMAGES);
            }
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsToRequest.toArray(new String[0]), ALL_PERMISSIONS_CODE);
        } else {
            sendTestNotification(); // Saglya permissions aslya ki notification pathva
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ALL_PERMISSIONS_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Toast.makeText(this, "Saglya Permissions Milalya!", Toast.LENGTH_SHORT).show();
                sendTestNotification();
            } else {
                Toast.makeText(this, "App chya purna features sathi permissions garjecha aahet.", Toast.LENGTH_LONG).show();
            }
        }
    }

//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        if (requestCode == NOTIFICATION_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//            sendTestNotification();
//        }
  //  }
}