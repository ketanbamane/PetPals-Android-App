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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;

import org.json.JSONObject;
import java.util.ArrayList;

public class AdoptionHome extends Fragment implements PaymentResultWithDataListener {

    String Logedusername, requestedPetName, requestedPetId, shelterUPI, shelterHoldername, requestedpetPrice;
    String filter = "All";
    Spinner paymentModeSpinner;

    // ArrayLists for data
    ArrayList<String> petId = new ArrayList<>();
    ArrayList<byte[]> petImage = new ArrayList<>();
    ArrayList<String> petName = new ArrayList<>();
    ArrayList<String> petBreed = new ArrayList<>();
    ArrayList<String> petAge = new ArrayList<>();
    ArrayList<String> petDescribe = new ArrayList<>();
    ArrayList<String> location = new ArrayList<>();
    ArrayList<String> adoptionStatus = new ArrayList<>();
    ArrayList<String> petPriceArr = new ArrayList<>();
    ArrayList<String> upiIdArr = new ArrayList<>();
    ArrayList<String> holderNameArr = new ArrayList<>();

    RecyclerView recyclerView;
    ChipGroup chips;
    Button btnSubmitAdoptionForm;
    EditText email, phone, adopterlocation;
    View formOverlay, adoptionFormCard;

    Toast singleToast;
    String emailPattern = "^[a-zA-Z0-9_+&-]+(?:\\.[a-zA-Z0-9_+&-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    String locationPattern="^[a-zA-Z]+\\s\\d+$";

    private void showSingleToast(String msg) {
        if (singleToast != null) singleToast.cancel();
        singleToast = Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT);
        singleToast.show();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_adoption_home, container, false);

        // Razorpay preload
        Checkout.preload(getContext().getApplicationContext());

        if (getArguments() != null) Logedusername = getArguments().getString("username");

        // UI Initialization
        recyclerView = view.findViewById(R.id.listing_ADP);
        StaggeredGridLayoutManager layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        chips = view.findViewById(R.id.chipGroupSet);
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

        chips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                filter = ((Chip) group.findViewById(checkedIds.get(0))).getText().toString();
                showSingleToast("Selected: " + filter);
                fetchAndStorePets();
                refreshList();
            }
        });
        fetchAndStorePets();
        refreshList();
        // UPDATED SUBMIT BUTTON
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

    // --- RAZORPAY LOGIC ---
    private void startPayment(String petName, String price) {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_RzTVizpBdPQJoH");

        try {
            JSONObject options = new JSONObject();
            options.put("name", "PetPals Adoption");
            options.put("description", "Adoption fee for " + petName);
            options.put("currency", "INR");

            // Conversion to Paisa
            double amountInPaisa = Double.parseDouble(price) * 100;
            options.put("amount", (long) amountInPaisa);

            options.put("prefill.contact", phone.getText().toString());
            options.put("prefill.email", email.getText().toString());

            checkout.open(getActivity(), options);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Payment Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // --- COMMON DB METHOD ---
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
            refreshList();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayID, PaymentData paymentData) {
        saveAdoptionToDB(razorpayID, "Paid");
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {
        CustomDailogBoxClass.showMessage(getContext(),"Payments ailed"+s);
    }

    // --- EXISTING METHODS ---
    private void fetchAndStorePets() {
        petId.clear(); petImage.clear(); petName.clear(); petBreed.clear();
        petAge.clear(); petDescribe.clear(); location.clear();
        adoptionStatus.clear(); petPriceArr.clear(); upiIdArr.clear(); holderNameArr.clear();

        AppDBHelper dbHelper = new AppDBHelper(getContext());
        String query  = "SELECT p.*, a.upi_id, a.account_holder FROM petListData p " +
                "JOIN appuser u ON p.petListedBy = u.username " +
                "LEFT JOIN AccountInfo a ON u.username = a.username_fk " +
                "WHERE u.accountState = 'Active' AND p.status = 'Available' ";

        if (!filter.equals("All")) {
            query += "AND p.petType = '" + filter + "' ";
        }
        query += "ORDER BY RANDOM()";

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                petId.add(cursor.getString(cursor.getColumnIndexOrThrow("id")));
                petName.add(cursor.getString(cursor.getColumnIndexOrThrow("petName")));
                petBreed.add(cursor.getString(cursor.getColumnIndexOrThrow("petBreed")));
                petAge.add(cursor.getString(cursor.getColumnIndexOrThrow("petAge")));
                petDescribe.add(cursor.getString(cursor.getColumnIndexOrThrow("petDescribe")));
                petImage.add(cursor.getBlob(cursor.getColumnIndexOrThrow("Image")));
                adoptionStatus.add(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                petPriceArr.add(cursor.getString(cursor.getColumnIndexOrThrow("petPrice")));
                String upi = cursor.getString(cursor.getColumnIndexOrThrow("upi_id"));
                String holder = cursor.getString(cursor.getColumnIndexOrThrow("account_holder"));
                upiIdArr.add(upi != null ? upi : "N/A");
                holderNameArr.add(holder != null ? holder : "N/A");
                location.add(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();
    }

    public void refreshList() {
        MyAdopterAdoption adapter = new MyAdopterAdoption(
                petId, petImage, petName, petBreed, petAge, petDescribe, location,
                adoptionStatus, petPriceArr, upiIdArr, holderNameArr, Logedusername,
                getContext(), (pId, name, upi, holdername, petPrice) -> {
            requestedPetId = pId;
            requestedPetName = name;
            shelterUPI = upi;
            shelterHoldername = holdername;
            requestedpetPrice = petPrice;
            formOverlay.setVisibility(View.VISIBLE);
            adoptionFormCard.setVisibility(View.VISIBLE);
        });
        recyclerView.setAdapter(adapter);
    }

    public boolean checkAdoptionForm() {
        String emailId = email.getText().toString().trim();
        String phoneNo = phone.getText().toString().trim();
        String loc = adopterlocation.getText().toString().trim();
        String selectedMode = paymentModeSpinner.getSelectedItem().toString();
        String addressRegex = "^[a-zA-Z0-9\\s,./-]+$";

        if (emailId.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Enter Email");
            return false;
        } else if (!emailId.matches(emailPattern)) {
            CustomDailogBoxClass.showMessage(getContext(), "Invalid Email");
            return false;
        } else if (phoneNo.length() != 10) {
            CustomDailogBoxClass.showMessage(getContext(), "Invalid Phone Number");
            return false;
        } else if (loc.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Enter Location");
            return false;

        }else if (loc.length() < 3) {
            CustomDailogBoxClass.showMessage(getContext(), "Location is too short");
            return false;
        }
        if (selectedMode.equalsIgnoreCase("How do you Pay?")) {
            CustomDailogBoxClass.showMessage(getContext(), "Select Payment Mode");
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