package com.example.petpalsapp;

import static android.app.Activity.RESULT_OK;
import static com.example.petpalsapp.ImageUtils.uriToBytes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import com.github.dhaval2404.imagepicker.ImagePicker;
import java.io.IOException;

public class AddListing extends Fragment {

    Uri uri;
    TextView t2;
    String Logedusername;

    EditText petName, Breed, Age, DescribePet, location, petPrice;
    RadioButton maleBtn, feMaleBtn;
    Spinner ptSpinner, spAgeUnit;

    ImageView imgView;
    CardView cardView;
    Button btnListing;

    AppDBHelper db;
    String DefaultLocation;
    String txtpetName, txtpetBreed, txtpetGender, txtpetType, txtPetDescribe, txtpetLocation, txtPetprice;
    String txtAgeValue, txtAgeUnit, finalAge;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_listing, container, false);

        // 1. Initialize DB first (Crash hovu naye mhanun)
        db = new AppDBHelper(getContext());

        // 2. Fetch Username from Arguments
        Logedusername = getArguments() != null ? getArguments().getString("username") : "Guest";

        // 3. Find Views
        t2 = view.findViewById(R.id.text2);
        imgView = view.findViewById(R.id.listingImg);
        cardView = view.findViewById(R.id.CardGallery);
        btnListing = view.findViewById(R.id.btnAddPetList);

        petName = view.findViewById(R.id.txt1);
        Breed = view.findViewById(R.id.txt2);
        Age = view.findViewById(R.id.txt3);
        DescribePet = view.findViewById(R.id.txtDescribe);
        location = view.findViewById(R.id.txtLocation);
        maleBtn = view.findViewById(R.id.rbMale);
        feMaleBtn = view.findViewById(R.id.rbFeMale);
        ptSpinner = view.findViewById(R.id.petTypespi);
        spAgeUnit = view.findViewById(R.id.spYear);
        petPrice = view.findViewById(R.id.txtPetPrice);

        // 4. Set Initial Data
        t2.setText(Logedusername);
        DefaultLocation = db.getShelterLocation(Logedusername);
        location.setText(DefaultLocation);

        // 5. Spinner Setup
        String[] ageUnits = {"Select Unit", "Weeks", "Months", "Years"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item, ageUnits);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAgeUnit.setAdapter(adapter);

        // 6. Image Picker Listener
        cardView.setOnClickListener(v -> ImagePicker.with(this)
                .crop(10, 10)
                .maxResultSize(1080, 1080)
                .start());

        // 7. Button Submit Listener
        btnListing.setOnClickListener(v -> {
            if (checkFilledDetails()) {
                try {
                    AnimalDetector detector = new AnimalDetector(getContext());
                    if (detector.isAnimal(uri)) {

                        // Database Insert call with price logic
                        boolean success = db.addPetListing(
                                uriToBytes(getContext(), uri), txtpetName, txtpetBreed, finalAge, txtpetGender, txtpetType, txtPetDescribe, Logedusername, txtpetLocation, txtPetprice // Already fetched in checkFilledDetails
                        );

                        if (success) {
                            CustomInfoMsg.showMessage(getContext(), "Listing added successfully");
                            clearForm();
                            // Pre-fill location again for next listing
                            location.setText(db.getShelterLocation(Logedusername));
                        }
                    } else {
                        CustomDailogBoxClass.showMessage(getContext(), "You must Choose an actual Animal photo");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        return view;
    }

    private boolean checkFilledDetails() {
        txtpetName = petName.getText().toString().trim();
        txtpetBreed = Breed.getText().toString().trim();
        txtAgeValue = Age.getText().toString().trim();
        txtPetDescribe = DescribePet.getText().toString().trim();
        txtpetLocation = location.getText().toString().trim();
        txtPetprice = petPrice.getText().toString().trim();

        if (uri == null) {
            CustomDailogBoxClass.showMessage(getContext(), "Please select pet image");
            return false;
        }
        if (txtpetName.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please enter pet name");
            return false;
        }
        if (txtpetBreed.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please enter pet breed");
            return false;
        }
        if (txtPetprice.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please enter pet Price");
            return false;
        }
        if (txtAgeValue.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please enter pet age number");
            return false;
        }

        txtAgeUnit = (spAgeUnit.getSelectedItem() != null) ? spAgeUnit.getSelectedItem().toString() : "";
        if (txtAgeUnit.equals("Select Unit") || txtAgeUnit.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please select age unit (Weeks/Months/Years)");
            return false;
        }

        finalAge = txtAgeValue + " " + txtAgeUnit;

        txtpetGender = maleBtn.isChecked() ? "Male" : feMaleBtn.isChecked() ? "Female" : "";
        if (txtpetGender.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please select gender");
            return false;
        }

        txtpetType = ptSpinner.getSelectedItem() != null ? ptSpinner.getSelectedItem().toString() : "";
        if (txtpetType.isEmpty() || txtpetType.equals("Which pet do you have?")) {
            CustomDailogBoxClass.showMessage(getContext(), "Please select pet type");
            return false;
        }

        if (txtPetDescribe.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please describe the pet");
            return false;
        }
        if (txtpetLocation.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please enter location");
            return false;
        }

        return true;
    }

    private void clearForm() {
        petName.setText("");
        Breed.setText("");
        Age.setText("");
        petPrice.setText(""); // Price field pan clear kara
        spAgeUnit.setSelection(0);
        DescribePet.setText("");
        location.setText("");
        maleBtn.setChecked(false);
        feMaleBtn.setChecked(false);
        ptSpinner.setSelection(0);
        imgView.setImageResource(R.drawable.outline_add_photo_alternate_24);
        uri = null;
        finalAge = "";
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri tempUri = data.getData();
            try {
                AnimalDetector detector = new AnimalDetector(getContext());
                if (detector.isAnimal(tempUri)) {
                    uri = tempUri;
                    imgView.setImageURI(uri);
                } else {
                    uri = null;
                    imgView.setImageResource(R.drawable.outline_add_photo_alternate_24);
                    CustomDailogBoxClass.showMessage(getContext(), "You must select an animal");
                }
            } catch (Exception e) {
                uri = null;
                e.printStackTrace();
            }
        } else {
            CustomDailogBoxClass.showMessage(getContext(), "Unable to select image");
        }
    }
}