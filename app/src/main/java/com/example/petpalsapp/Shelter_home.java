package com.example.petpalsapp;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class Shelter_home extends Fragment implements MyAdoptorShelter.OnUpdateClickListener {

    String Logedusername;

    // ArrayLists vaprun data manage kela
    ArrayList<String> petId, petName, petBreed, petAge, petDescribe, petLocation, status, petType, petGender, petPriceArr;
    ArrayList<byte[]> petImage;

    RecyclerView recyclerView;
    FrameLayout updateFormContainer;
    View formOverlay;

    EditText upName, upBreed, upAge, upDescribe, upLocation, upPrice;
    Spinner upAgeUnit, upPetType;
    RadioButton upMale, upFemale;
    Button btnSubmitUpdate, btnCancelUpdate;
    int selectedPetId = -1;
    ImageView upImage;
    Uri updateUri;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shelter_home, container, false);

        if (getArguments() != null) Logedusername = getArguments().getString("username");

        recyclerView = view.findViewById(R.id.listing_RCV);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        initUpdateForm(view);
        refreshList();
        return view;
    }

    private void fetchAndStorePets() {
        // Initialize ArrayLists
        petId = new ArrayList<>(); petImage = new ArrayList<>(); petName = new ArrayList<>();
        petBreed = new ArrayList<>(); petAge = new ArrayList<>(); petDescribe = new ArrayList<>();
        petLocation = new ArrayList<>(); status = new ArrayList<>(); petType = new ArrayList<>();
        petGender = new ArrayList<>(); petPriceArr = new ArrayList<>();

        AppDBHelper dbHelper = new AppDBHelper(getContext());
        android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM petListData WHERE petListedBy = ? ORDER BY id DESC", new String[]{Logedusername});

        if (cursor.moveToFirst()) {
            do {
                petId.add(cursor.getString(cursor.getColumnIndexOrThrow("id")));
                petName.add(cursor.getString(cursor.getColumnIndexOrThrow("petName")));
                petBreed.add(cursor.getString(cursor.getColumnIndexOrThrow("petBreed")));
                petAge.add(cursor.getString(cursor.getColumnIndexOrThrow("petAge")));
                petDescribe.add(cursor.getString(cursor.getColumnIndexOrThrow("petDescribe")));
                petImage.add(cursor.getBlob(cursor.getColumnIndexOrThrow("Image")));
                petLocation.add(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                status.add(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                petType.add(cursor.getString(cursor.getColumnIndexOrThrow("petType")));
                petGender.add(cursor.getString(cursor.getColumnIndexOrThrow("petGender")));
                petPriceArr.add(cursor.getString(cursor.getColumnIndexOrThrow("petPrice")));
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();
    }

    public void refreshList() {
        fetchAndStorePets();
        if (!petName.isEmpty()) {
            // Navin Constructor (Fakt OnUpdateClickListener pathvla aahe)
            MyAdoptorShelter myAdopter = new MyAdoptorShelter(
                    petId, petImage, petName, petBreed, petAge, petDescribe, status,
                    petLocation, petType, petGender, petPriceArr, getContext(),
                    this
            );
            recyclerView.setAdapter(myAdopter);
        }
    }

    private void initUpdateForm(View view) {
        updateFormContainer = view.findViewById(R.id.updateFormContainer);
        formOverlay = view.findViewById(R.id.formOverlay);
        upName = view.findViewById(R.id.updateTxt1);
        upBreed = view.findViewById(R.id.updateTxt2);
        upAge = view.findViewById(R.id.updateTxt3);
        upAgeUnit = view.findViewById(R.id.updateSpYear);
        upPetType = view.findViewById(R.id.updatePetTypeSpi);
        upDescribe = view.findViewById(R.id.updateTxtDescribe);
        upLocation = view.findViewById(R.id.updateTxtLocation);
        upMale = view.findViewById(R.id.updateRbMale);
        upFemale = view.findViewById(R.id.updateRbFemale);
        upPrice = view.findViewById(R.id.PriceTxt3);
        btnSubmitUpdate = view.findViewById(R.id.btnSubmitUpdate);
        btnCancelUpdate = view.findViewById(R.id.btnCancelUpdate);
        upImage = view.findViewById(R.id.listingImgUpdate);

        // Spinner Setup
        String[] units = {"Select Unit", "Weeks", "Months", "Years"};
        ArrayAdapter<String> ageAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, units);
        ageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        upAgeUnit.setAdapter(ageAdapter);

        upImage.setOnClickListener(v -> com.github.dhaval2404.imagepicker.ImagePicker.with(this).crop(10, 10).start());

        btnSubmitUpdate.setOnClickListener(v -> {
            String ageVal = upAge.getText().toString().trim();
            String ageUnit = upAgeUnit.getSelectedItem().toString();

            if (ageVal.isEmpty() || ageUnit.equals("Select Unit")) {
                CustomDailogBoxClass.showMessage(getContext(), "Please provide age and unit");
                return;
            }

            String combinedAge = ageVal + " " + ageUnit;
            AppDBHelper db = new AppDBHelper(getContext());

            boolean success = db.updatePetListing(
                    getContext(), updateUri, upName.getText().toString(), upBreed.getText().toString(),
                    combinedAge, upMale.isChecked()?"Male":"Female", upPetType.getSelectedItem().toString(),
                    upDescribe.getText().toString(), Logedusername, upLocation.getText().toString(),
                    upPrice.getText().toString(), selectedPetId
            );

            if (success) {
                CustomInfoMsg.showMessage(getContext(), "Updated!");
                hideForm();
                refreshList(); // List refresh kara
            }
        });
        btnCancelUpdate.setOnClickListener(v -> hideForm());
    }

    @Override
    public void onUpdateClick(int position) {
        selectedPetId = Integer.parseInt(petId.get(position));
        upName.setText(petName.get(position));
        upBreed.setText(petBreed.get(position));
        upPrice.setText(petPriceArr.get(position));
        upDescribe.setText(petDescribe.get(position));
        upLocation.setText(petLocation.get(position));

        // Fixed Age Logic
        if (petAge.get(position) != null && petAge.get(position).contains(" ")) {
            String[] ageParts = petAge.get(position).split(" ");
            upAge.setText(ageParts[0]);
            ArrayAdapter<String> ageAdapter = (ArrayAdapter<String>) upAgeUnit.getAdapter();
            int unitPos = ageAdapter.getPosition(ageParts[1]);
            if (unitPos >= 0) upAgeUnit.setSelection(unitPos);
        }

        // Fixed Spinner Logic
        if (petType.get(position) != null) {
            ArrayAdapter<CharSequence> typeAdapter = (ArrayAdapter<CharSequence>) upPetType.getAdapter();
            int typePos = typeAdapter.getPosition(petType.get(position));
            if (typePos >= 0) upPetType.setSelection(typePos);
        }

        // Fixed Gender logic
        if ("Male".equalsIgnoreCase(petGender.get(position))) upMale.setChecked(true);
        else if ("Female".equalsIgnoreCase(petGender.get(position))) upFemale.setChecked(true);

        if (petImage.get(position) != null) {
            upImage.setImageBitmap(BitmapFactory.decodeByteArray(petImage.get(position), 0, petImage.get(position).length));
        }

        updateFormContainer.setVisibility(View.VISIBLE);
        formOverlay.setVisibility(View.VISIBLE);
    }

    private void hideForm() {
        updateFormContainer.setVisibility(View.GONE);
        formOverlay.setVisibility(View.GONE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == android.app.Activity.RESULT_OK && data != null) {
            updateUri = data.getData();
            upImage.setImageURI(updateUri);
        }
    }
}