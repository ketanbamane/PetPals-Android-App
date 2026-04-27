package com.example.petpalsapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class VetsPageusers extends AppCompatActivity {
String Logedusername;

BottomNavigationView btmNav;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vets_pageusers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Logedusername=getIntent().getStringExtra("username");

        btmNav=findViewById(R.id.bottomNavigationadopter);

        replaceFragment(new SearchVet());
        btmNav.setOnNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.homes) {
           replaceFragment(new SearchVet());
            }if (itemId==R.id.requestss){
                replaceFragment(new HandleAppointments());
            }if (itemId==R.id.artical){
                replaceFragment(new ViewPost());
            }if (itemId==R.id.routine){
                replaceFragment(new MyRoutineFragment());
            }
            return true;
        });


    }
    private void replaceFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username",Logedusername);
        bundle.putString("userRole","Adopter");
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adopterFrame, fragment)
                .commit();
    }

}