package com.example.petpalsapp;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import de.hdodenhof.circleimageview.CircleImageView;

public class BookAppointment extends DialogFragment {

    String Logedusername;
    String Settime, setdate;

    TextView txtvetTime, txtspecification, txtvetNames;
    TextView txttime, txtdate;
    EditText txtreason;
    CircleImageView dp;
    String veterianuserid;
    Button button;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_book_appointment, container, false);

        txtvetTime = view.findViewById(R.id.vetTime);
        txtspecification = view.findViewById(R.id.specification);
        txtvetNames = view.findViewById(R.id.txtvetName);
        dp = view.findViewById(R.id.vetDp);

        txtdate = view.findViewById(R.id.date);
        txttime = view.findViewById(R.id.time);
        txtreason = view.findViewById(R.id.reason);

        button=view.findViewById(R.id.btnBook);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            txtvetNames.setText(getArguments().getString("drName"));
            txtspecification.setText(getArguments().getString("specialist"));
           veterianuserid=getArguments().getString("vetName");
            String openingTime = getArguments().getString("opening");
            String closingTime = getArguments().getString("closing");
            txtvetTime.setText(openingTime + " - " + closingTime);

            byte[] imageByte = getArguments().getByteArray("image");
            if (imageByte != null) {
                dp.setImageBitmap(
                        BitmapFactory.decodeByteArray(imageByte, 0, imageByte.length)
                );
            } else {
                dp.setImageResource(R.drawable.gallery);
            }
        }

        txttime.setOnClickListener(v ->
                TimePickerUtil.showTimePicker(requireContext(), txttime, time -> Settime = time));

        txtdate.setOnClickListener(v ->
                TimePickerUtil.showDatePicker(requireContext(), txtdate, date -> setdate = date));
        button.setOnClickListener(v ->{
            if (checkInput()){

String date=txtdate.getText().toString();
String time=txttime.getText().toString();
String reason=txtreason.getText().toString();
String drName=txtvetNames.getText().toString();
String patientName=Logedusername;

                AppDBHelper dbHelper = new AppDBHelper(getContext());
               boolean requestd=  dbHelper.requestAppointment(veterianuserid,date,time,reason,drName,patientName);

               if (requestd){
                   CustomInfoMsg.showMessage(getContext(),"Your Appointment is Booked");
                   cleanInput();
               }else {
                   CustomInfoMsg.showMessage(getContext(),"Something Went Wrong");
               }
            }
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }
    boolean checkInput(){
        if (txtdate.getText().toString().equals("Select Date")) {
            CustomDailogBoxClass.showMessage(getContext(),"Please select Date");
            return false;}
        if (txttime.getText().toString().equals("Select Time")){
            CustomDailogBoxClass.showMessage(getContext(),"Please select Time");
            return false;}
        if (txtreason.getText().toString().trim().isEmpty()) {
            CustomDailogBoxClass.showMessage(getContext(),"Please Enter Reason");
            return false;}
        return true;
    }
    public  void cleanInput(){
        txtdate.setText("Select Date");
        txttime.setText("Select Time");
        txtreason.setText("");
    }
}
