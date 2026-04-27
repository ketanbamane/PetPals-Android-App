package com.example.petpalsapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashBoard extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dash_board);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        bottomNavigationView = findViewById(R.id.bottomNavigationShelter);

        bottomNavigationView.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.users) {
                replaceFragment(new SeeAdopter());
            } else if (item.getItemId() == R.id.shelters) {
                replaceFragment(new SeeShelters());
            } else if (item.getItemId() == R.id.vets) {
                replaceFragment(new SeeVets());
            }
            return true;
        });
        replaceFragment(new SeeAdopter());
    }
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.AdminFrame, fragment)
                .commit();
    }
}