package com.example.petpalsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SheltersPage extends AppCompatActivity {
    FrameLayout shelterFrame;
    BottomNavigationView bottomNavigationView;
    CardView petLicesnse,vetCrads;

    private String logedUsername;
    String LogedUserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelters_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        shelterFrame = findViewById(R.id.shelterFrame);
        bottomNavigationView = findViewById(R.id.bottomNavigationShelter);
        petLicesnse = findViewById(R.id.petCertify);


        logedUsername = getIntent().getStringExtra("Loginusername");
        LogedUserRole = getIntent().getStringExtra("LoginuserRole");
        vetCrads=findViewById(R.id.vetCard);

        vetCrads.setOnClickListener(view -> {
            Intent intent=new Intent(SheltersPage.this,FlashScreenVet.class);
            intent.putExtra("Loginusername",logedUsername);
            startActivity(intent);
        });



        replaceFragment(new Shelter_home());


        bottomNavigationView.setOnNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.home) {
                replaceFragment(new Shelter_home());
            } else if (itemId == R.id.requests) {
                replaceFragment(new AdoptionRequestCheck());
            } else if (itemId == R.id.profile) {
                replaceFragment(new User_Account());
            } else if (itemId == R.id.reels) {

                Intent intent = new Intent(SheltersPage.this, ReelsFlash.class);
                intent.putExtra("Loginusername", logedUsername);
                startActivity(intent);

            } else if (itemId == R.id.addList) {
                replaceFragment(new AddListing());
            }
            return true;
        });

        petLicesnse.setOnClickListener(v -> replaceFragment(new GetCertificate()));
    }

    // HELPER METHOD TO PASS USERNAME TO FRAGMENT
    private void replaceFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username", logedUsername);
        bundle.putString("userRole", LogedUserRole);
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.shelterFrame, fragment)
                .commit();
    }

    public void updateActivityUsername(String newUsername) {
        this.logedUsername = newUsername;
    }
}