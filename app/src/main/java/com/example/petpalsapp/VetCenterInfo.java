package com.example.petpalsapp;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.database.Cursor;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class VetCenterInfo extends Fragment {

    String Logedusername;

    TextView centerStartTime, centerCloseTime;
    TimePickerDialog timePickerDialog;

    EditText edCenterName, edLocation,edVet;
    CheckBox cb1, cb2, cb3, cb4, cb5, cb6, cb7, cb8;
    Button btnUpdate;

    CardView backCard;

    String CenterName, Location, Specialist, OpeningTime, ClosingTime,vetName;
    List<String> selectedList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_vet_center_info, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        // init views
        edCenterName = view.findViewById(R.id.centerName);
        edLocation = view.findViewById(R.id.centerLocation);
        edVet = view.findViewById(R.id.drName);


        centerStartTime = view.findViewById(R.id.startingTime);
        centerCloseTime = view.findViewById(R.id.closingTime);

        backCard=view.findViewById(R.id.bckBtn);

        btnUpdate = view.findViewById(R.id.btnupdate);

        cb1 = view.findViewById(R.id.cb1);
        cb2 = view.findViewById(R.id.cb2);
        cb3 = view.findViewById(R.id.cb3);
        cb4 = view.findViewById(R.id.cb4);
        cb5 = view.findViewById(R.id.cb5);
        cb6 = view.findViewById(R.id.cb6);
        cb7 = view.findViewById(R.id.cb7);
        cb8 = view.findViewById(R.id.cb8);

        // fetch DB data
        fetchClinicDAta();

        // set data
        if (CenterName != null) edCenterName.setText(CenterName);
        if (vetName != null) edVet.setText(vetName);
        if (Location != null) edLocation.setText(Location);
        if (OpeningTime != null) centerStartTime.setText(OpeningTime);
        if (ClosingTime != null) centerCloseTime.setText(ClosingTime);

        // apply old specialist values FIRST
        applySpecialistChecks();

        // now attach checkbox listeners
        setupCheckboxListeners();

        centerStartTime.setOnClickListener(v -> {

                TimePickerUtil.showTimePicker(
                        requireContext(),
                        centerStartTime,
                        time -> OpeningTime = time
                );
        });

        centerCloseTime.setOnClickListener(v -> {
                 TimePickerUtil.showTimePicker(
                        requireContext(),
                        centerCloseTime,
                        time -> ClosingTime = time
                );
        });

        btnUpdate.setOnClickListener(v -> {
            if (checkUpdateInfo()) {
                String finalString = TextUtils.join(",", selectedList);
                String clinicName = edCenterName.getText().toString().trim();
                String location = edLocation.getText().toString().trim();
                String specialist = finalString;
                String openTime = OpeningTime;
                String closeTime = ClosingTime;
                String vetName=edVet.getText().toString().trim();


                AppDBHelper db = new AppDBHelper(getContext());
                Boolean Updatedata=db.updateCentreInfo(Logedusername,clinicName,location,specialist,openTime,closeTime,vetName);
                if (Updatedata){
                CustomInfoMsg.showMessage(getContext(), "Updated Successfully");}
            }
        });

        backCard.setOnClickListener(view1 -> {
          //replaceFragment(new AdoptionHome());
        });



        return view;
    }


    private void initTimerPicker(TextView timing) {

        TimePickerDialog.OnTimeSetListener timeSetListener =
                (TimePicker timePicker, int hourOfDay, int minute) -> {

                    int hour = hourOfDay;
                    String amPm;

                    if (hour == 0) { hour = 12; amPm = "AM"; }
                    else if (hour < 12) { amPm = "AM"; }
                    else if (hour == 12) { amPm = "PM"; }
                    else { hour -= 12; amPm = "PM"; }

                    String formattedMinute = (minute < 10) ? "0" + minute : String.valueOf(minute);
                    String time = hour + ":" + formattedMinute + " " + amPm;

                    timing.setText(time);


                    if (timing.getId() == R.id.startingTime) {
                        OpeningTime = time;
                    } else if (timing.getId() == R.id.closingTime) {
                        ClosingTime = time;
                    }
                };

        Calendar cal = Calendar.getInstance();
        int hrs = cal.get(Calendar.HOUR_OF_DAY);
        int min = cal.get(Calendar.MINUTE);

        timePickerDialog = new TimePickerDialog(
                getContext(),
                AlertDialog.THEME_HOLO_DARK,
                timeSetListener,
                hrs,
                min,
                false
        );
    }



    private void fetchClinicDAta() {

        AppDBHelper dbHelper = new AppDBHelper(getContext());

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM specialist WHERE vetName = ?",
                new String[]{Logedusername}
        );

        if (cursor.moveToFirst()) {
            CenterName = cursor.getString(cursor.getColumnIndexOrThrow("clinicname"));
            Location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
            Specialist = cursor.getString(cursor.getColumnIndexOrThrow("specialist"));
            OpeningTime = cursor.getString(cursor.getColumnIndexOrThrow("openTime"));
            ClosingTime = cursor.getString(cursor.getColumnIndexOrThrow("closeTime"));
            vetName=cursor.getString(cursor.getColumnIndexOrThrow("drName"));
        }

        cursor.close();
    }


    private void applySpecialistChecks() {

        if (Specialist == null) return;

        String[] saved = Specialist.split(",");

        for (String s : saved) {
            selectedList.add(s.trim());
        }

        CheckBox[] all = {cb1, cb2, cb3, cb4, cb5, cb6, cb7, cb8};

        for (CheckBox cb : all) {
            if (selectedList.contains(cb.getText().toString())) {
                cb.setChecked(true);
            }
        }
    }



    private void setupCheckboxListeners() {
        handleCheckbox(cb1, "Companion Animal");
        handleCheckbox(cb2, "Large Animal");
        handleCheckbox(cb3, "Mixed Animal");
        handleCheckbox(cb4, "Radiology");
        handleCheckbox(cb5, "Animal Surgeon");
        handleCheckbox(cb6, "Dermatology");
        handleCheckbox(cb7, "Ophthalmology");
        handleCheckbox(cb8, "Pathologist");
    }

    private void handleCheckbox(CheckBox checkBox, String value) {
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedList.contains(value)) selectedList.add(value);
            } else {
                selectedList.remove(value);
            }
        });
    }



    public boolean checkUpdateInfo() {

        if (edCenterName.getText().toString().trim().isEmpty()) {
            edCenterName.setError("Please enter center name");
            CustomDailogBoxClass.showMessage(getContext(), "Please Enter Center Name");
            return false;

        } else if (edLocation.getText().toString().trim().isEmpty()) {
            edLocation.setError("Please enter location");
            CustomDailogBoxClass.showMessage(getContext(), "Please Enter Center Location");
            return false;

        } else if (selectedList.isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please Select Specialist");
            return false;

        } else if (OpeningTime == null || OpeningTime.trim().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please Select Opening Time");
            return false;

        } else if (ClosingTime == null || ClosingTime.trim().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(), "Please Select Closing Time");
            return false;

        } else if(edVet.getText().toString().trim().isEmpty()){
            CustomDailogBoxClass.showMessage(getContext(), "Please enter your Name");
            return false;
        }else {
            return true;
        }
    }
    private void replaceFragment(Fragment fragment) {

        Bundle bundle = new Bundle();
        bundle.putString("username", Logedusername);
        fragment.setArguments(bundle);

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adopterFrame, fragment)
                .addToBackStack(null)
                .commit();
    }

}
