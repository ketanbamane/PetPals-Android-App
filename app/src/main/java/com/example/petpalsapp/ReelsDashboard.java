package com.example.petpalsapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ReelsDashboard extends AppCompatActivity {
    String  logedUsername;

    BottomNavigationView bottomNavigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reels_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        logedUsername = getIntent().getStringExtra("username");
        bottomNavigationView=findViewById(R.id.bottomNavigationadopter);
        replaceFragment(new ReelsFragment());
        bottomNavigationView.setOnNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.home) {
               replaceFragment(new ReelsFragment());
            } else if (itemId == R.id.add) {
            replaceFragment(new CreateReels());
            } else if (itemId == R.id.post) {
                replaceFragment(new YourReelsFragment());
            }else if(itemId==R.id.draft){
                replaceFragment(new DraftReelsFragment());
            }
            return true;
        });

    }
    private void replaceFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username", logedUsername);
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adopterFrame, fragment)
                .commit();
    }
}