package com.example.petpalsapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;

public class AdopterPage extends AppCompatActivity implements PaymentResultWithDataListener {
String  logedUsername,LogedUserRole ;

BottomNavigationView bottomNavigationView;
CardView vets;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adopter_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        logedUsername = getIntent().getStringExtra("Loginusername");
        LogedUserRole= getIntent().getStringExtra("LoginuserRole");


        bottomNavigationView=findViewById(R.id.bottomNavigationadopter);

        vets=findViewById(R.id.vet);
        vets.setOnClickListener(view -> {
            Intent intent=new Intent(AdopterPage.this,FlashScreenVet.class);
            intent.putExtra("Loginusername",logedUsername);
            startActivity(intent);
        });

        replaceFragment(new AdoptionHome());

        bottomNavigationView.setOnNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.adp_home) {
                replaceFragment(new AdoptionHome());
            } else if (itemId == R.id.adp_adopt) {
                replaceFragment(new AdoptionRequestsByAdopter());
            } else if (itemId == R.id.adp_like) {
                replaceFragment(new LikedPets());
            } else if (itemId == R.id.adp_reels) {
                Intent intent=new Intent(AdopterPage.this,ReelsFlash.class);
                intent.putExtra("Loginusername",logedUsername);
                startActivity(intent);
            } else if (itemId == R.id.adp_profile) {
                replaceFragment(new User_Account());
            }
            return true;
        });



    }
    private void replaceFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username", logedUsername);
        bundle.putString("userRole", LogedUserRole);
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adopterFrame, fragment)
                .commit();
    }
    @Override
    public void onPaymentSuccess(String razorpayPaymentID, PaymentData paymentData) {
        // Current Fragment shodha (AdoptionHome)
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.adopterFrame); // Ithe tumcha container ID taka

        if (fragment instanceof AdoptionHome) {
            ((AdoptionHome) fragment).onPaymentSuccess(razorpayPaymentID, paymentData);
        }
    }

    @Override
    public void onPaymentError(int code, String response, PaymentData paymentData) {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.adopterFrame);

        if (fragment instanceof AdoptionHome) {
            ((AdoptionHome) fragment).onPaymentError(code, response, paymentData);
        }
    }
    public void updateActivityUsername(String newUsername) {
        this.logedUsername = newUsername;
    }
}