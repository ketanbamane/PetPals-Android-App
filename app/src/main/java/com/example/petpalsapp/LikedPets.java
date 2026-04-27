package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;

import org.json.JSONObject;
import java.util.ArrayList;

public class LikedPets extends Fragment implements PaymentResultWithDataListener {

    String Logedusername, requestedPetName, requestedPetId, requestedpetPrice, shelterUPI, shelterHoldername;
    Spinner paymentModeSpinner;

    ArrayList<String> petIdList = new ArrayList<>();
    ArrayList<byte[]> petImageList = new ArrayList<>();
    ArrayList<String> petNameList = new ArrayList<>();
    ArrayList<String> petBreedList = new ArrayList<>();
    ArrayList<String> petAgeList = new ArrayList<>();
    ArrayList<String> petDescribeList = new ArrayList<>();
    ArrayList<String> locationList = new ArrayList<>();
    ArrayList<String> adoptionStatusList = new ArrayList<>();
    ArrayList<String> petPriceList = new ArrayList<>();
    ArrayList<String> upiIdList = new ArrayList<>();
    ArrayList<String> holderNameList = new ArrayList<>();

    RecyclerView recyclerView;
    Button btnSubmitAdoptionForm;
    EditText email, phone, adopterlocation;
    View formOverlay, adoptionFormCard;

    String emailPattern = "^[a-zA-Z0-9_+&-]+(?:\\.[a-zA-Z0-9_+&-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_liked_pets, container, false);

        Checkout.preload(getContext().getApplicationContext());

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        recyclerView = view.findViewById(R.id.LikedPet);
        StaggeredGridLayoutManager layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        btnSubmitAdoptionForm = view.findViewById(R.id.form_submit);
        email = view.findViewById(R.id.form_email);
        phone = view.findViewById(R.id.form_phone);
        adopterlocation = view.findViewById(R.id.form_location);
        formOverlay = view.findViewById(R.id.formOverlay);
        adoptionFormCard = view.findViewById(R.id.adoptionFormCard);
        paymentModeSpinner = view.findViewById(R.id.PayMethods);

        formOverlay.setOnClickListener(v -> {
            formOverlay.setVisibility(View.GONE);
            adoptionFormCard.setVisibility(View.GONE);
        });

        fetchAndStorePets();

        btnSubmitAdoptionForm.setOnClickListener(v -> {
            if (checkAdoptionForm()) {
                String selectedMode = paymentModeSpinner.getSelectedItem().toString();

                if (selectedMode.equalsIgnoreCase("Online Payment")) {
                    startPayment(requestedPetName, requestedpetPrice);
                } else {
                    saveAdoptionToDB("CASH", "Unpaid");
                }
            }
        });

        return view;
    }

    private void startPayment(String petName, String price) {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_RzTVizpBdPQJoH");

        try {
            JSONObject options = new JSONObject();
            options.put("name", "PetPals Adoption");
            options.put("description", "Adoption fee for " + petName);
            options.put("currency", "INR");

            double amountInPaisa = Double.parseDouble(price) * 100;
            options.put("amount", (long) amountInPaisa);

            options.put("prefill.contact", phone.getText().toString());
            options.put("prefill.email", email.getText().toString());

            checkout.open(getActivity(), options);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Payment Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void saveAdoptionToDB(String txnId, String payStatus) {
        AppDBHelper DB = new AppDBHelper(getContext());
        boolean success = DB.requestAdoptionWithPayment(
                Integer.parseInt(requestedPetId),
                Logedusername,
                email.getText().toString(),
                phone.getText().toString(),
                adopterlocation.getText().toString(),
                payStatus,
                txnId
        );

        if (success) {
            CustomInfoMsg.showMessage(getContext(), "Request for " + requestedPetName + " sent Successfully!");
            clearAdoptionForm();
            formOverlay.setVisibility(View.GONE);
            adoptionFormCard.setVisibility(View.GONE);
            fetchAndStorePets();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayID, PaymentData paymentData) {
        saveAdoptionToDB(razorpayID, "Paid");
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {
        CustomDailogBoxClass.showMessage(getContext(), "Payment Failed: " + s);
    }

    private void fetchAndStorePets() {
        petIdList.clear(); petImageList.clear(); petNameList.clear(); petBreedList.clear();
        petAgeList.clear(); petDescribeList.clear(); locationList.clear();
        adoptionStatusList.clear(); petPriceList.clear(); upiIdList.clear(); holderNameList.clear();

        AppDBHelper dbHelper = new AppDBHelper(getContext());

        // Joining petListData with likedPost and AccountInfo
        String query = "SELECT p.*, a.upi_id, a.account_holder FROM petListData p " +
                "INNER JOIN likedPost l ON p.id = l.petId " +
                "JOIN appuser u ON p.petListedBy = u.username " +
                "LEFT JOIN AccountInfo a ON u.username = a.username_fk " +
                "WHERE l.likedBy = ? AND p.status = 'Available' AND u.accountState = 'Active'";

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{Logedusername});

        if (cursor.moveToFirst()) {
            do {
                petIdList.add(cursor.getString(cursor.getColumnIndexOrThrow("id")));
                petNameList.add(cursor.getString(cursor.getColumnIndexOrThrow("petName")));
                petBreedList.add(cursor.getString(cursor.getColumnIndexOrThrow("petBreed")));
                petAgeList.add(cursor.getString(cursor.getColumnIndexOrThrow("petAge")));
                petDescribeList.add(cursor.getString(cursor.getColumnIndexOrThrow("petDescribe")));
                petImageList.add(cursor.getBlob(cursor.getColumnIndexOrThrow("Image")));
                locationList.add(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                adoptionStatusList.add(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                petPriceList.add(cursor.getString(cursor.getColumnIndexOrThrow("petPrice")));

                String upi = cursor.getString(cursor.getColumnIndexOrThrow("upi_id"));
                String holder = cursor.getString(cursor.getColumnIndexOrThrow("account_holder"));
                upiIdList.add(upi != null ? upi : "N/A");
                holderNameList.add(holder != null ? holder : "N/A");
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();
        refreshList();
    }

    public void refreshList() {
        MyAdopterAdoption adapter = new MyAdopterAdoption(
                petIdList, petImageList, petNameList, petBreedList, petAgeList,
                petDescribeList, locationList, adoptionStatusList, petPriceList,
                upiIdList, holderNameList, Logedusername, getContext(),
                (pId, name, upi, holdername, petPrice) -> {
                    requestedPetId = pId;
                    requestedPetName = name;
                    shelterUPI = upi;
                    shelterHoldername = holdername;
                    requestedpetPrice = petPrice;
                    formOverlay.setVisibility(View.VISIBLE);
                    adoptionFormCard.setVisibility(View.VISIBLE);
                }
        );
        recyclerView.setAdapter(adapter);
    }

    public boolean checkAdoptionForm() {
        String emailId = email.getText().toString().trim();
        String phoneNo = phone.getText().toString().trim();
        String loc = adopterlocation.getText().toString().trim();

        if (emailId.isEmpty() || !emailId.matches(emailPattern)) {
            CustomDailogBoxClass.showMessage(getContext(), "Valid Email Required");
            return false;
        } else if (phoneNo.length() != 10) {
            CustomDailogBoxClass.showMessage(getContext(), "10 Digit Phone Required");
            return false;
        } else if (loc.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Location Required");
            return false;
        }
        return true;
    }

    public void clearAdoptionForm() {
        email.setText(null);
        phone.setText(null);
        adopterlocation.setText(null);
    }
}