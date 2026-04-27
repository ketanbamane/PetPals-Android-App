package com.example.petpalsapp;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;

import java.io.File;
import java.io.FileOutputStream;

public class VeterinarianPage extends AppCompatActivity implements PaymentResultWithDataListener {

    String logedUsername, LogedUserRole;

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    BottomNavigationView bottomNavigationView;
    ImageView imageView;
    TextView txtVetname,txtEmail;
    CardView vetcenter;



    AppDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_veterinarian_page);

        db=new AppDBHelper(this);

        logedUsername = getIntent().getStringExtra("Loginusername");
        LogedUserRole = getIntent().getStringExtra("LoginuserRole");

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.nav_view);

        imageView = navigationView.getHeaderView(0).findViewById(R.id.VetImageNV);
        txtVetname = navigationView.getHeaderView(0).findViewById(R.id.vetNameNV);
        txtEmail = navigationView.getHeaderView(0).findViewById(R.id.emailNV);




        replaceFragment(new AdoptionHome());

        vetcenter = findViewById(R.id.Center);
        vetcenter.setOnClickListener(v -> {
            replaceFragment(new VetCenterInfo());
        });

        bottomNavigationView = findViewById(R.id.bottomNavigationadopter);
        bottomNavigationView.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.homes) {
                replaceFragment(new AdoptionHome());
            } else if (item.getItemId() == R.id.requestss) {
                replaceFragment(new HandleAppointments());
            } else if (item.getItemId() == R.id.todays) {
                replaceFragment(new TodaysAppointmentsFragment());
            }else if(item.getItemId()==R.id.artical){

                replaceFragment(new CreatePost());
            }
            return true;
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.adp_home) {
               replaceFragment(new AdoptionHome());
            }
            else if (id == R.id.adp_adopt) {
                replaceFragment(new AdoptionRequestsByAdopter());
            }
            else if (id == R.id.adp_like) {
               replaceFragment(new LikedPets());
            }
            else if (id == R.id.adp_profile) {
                replaceFragment(new User_Account());
            } else if (id==R.id.your_post) {
                replaceFragment(new ViewPost());
            } else if (id == R.id.adp_reels) {
                Intent intent=new Intent(VeterinarianPage.this,ReelsFlash.class);
                intent.putExtra("Loginusername",logedUsername);
                startActivity(intent);
            }  else if (id==R.id.draff) {
                DraftPostsFragment fragment =
                        DraftPostsFragment.newInstance(logedUsername);

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.adopterFrame, fragment)
                        .addToBackStack(null)
                        .commit();

            }
            drawerLayout.closeDrawers();

            return true;
        });

        Cursor userData = db.fetchUserData(logedUsername);
        if (userData.getCount() == 0) {
            CustomDailogBoxClass.showMessage(this, "Failed to get data");
        } else {
            while (userData.moveToNext()) {


                txtEmail.setText(userData.getString(4));
                txtVetname.setText(logedUsername);
                byte[] imageBytes = userData.getBlob(6);



                if (imageBytes != null && imageBytes.length > 0) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    Uri imageUri = saveBitmapAndGetUri(bitmap);
                    imageView.setImageURI(imageUri);

                } else {
                    imageView.setImageResource(R.drawable.gallery);
                }
            }
        }
        userData.close();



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
    private Uri saveBitmapAndGetUri(Bitmap bitmap) {
        try {
            File file = new File(this.getCacheDir(), "profile_temp.png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            return Uri.fromFile(file);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void updateActivityUsername(String newUsername) {
        this.logedUsername = newUsername;
    }

    @Override
    public void onPaymentSuccess(String s, PaymentData paymentData) {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.adopterFrame); // Ithe tumcha container ID taka

        if (fragment instanceof AdoptionHome) {
            ((AdoptionHome) fragment).onPaymentSuccess(s, paymentData);
        }
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.adopterFrame);

        if (fragment instanceof AdoptionHome) {
            ((AdoptionHome) fragment).onPaymentError(i, s, paymentData);
        }
    }
}
