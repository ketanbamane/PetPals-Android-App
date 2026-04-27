package com.example.petpalsapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

public class MyAdopterAdoptionRequestuser extends RecyclerView.Adapter<MyAdopterAdoptionRequestuser.MyviewHolderAdopter> {


    private final ArrayList<String> petIdList = new ArrayList<>();
    private final ArrayList<byte[]> imageList = new ArrayList<>();
    private final ArrayList<String> petNameList = new ArrayList<>();
    private final ArrayList<String> petBreedList = new ArrayList<>();
    private final ArrayList<String> petAgeList = new ArrayList<>();


    private final ArrayList<String> requestIdList = new ArrayList<>();
    private final ArrayList<String> requestStatusList = new ArrayList<>();
    private final ArrayList<String> paymentStatusList = new ArrayList<>();
    private final ArrayList<String> transactionIdList = new ArrayList<>();

    private final Context context;

    public MyAdopterAdoptionRequestuser(String[] petId, byte[][] image, String[] petName, String[] petAge,
                                        String[] petBreed, String[] requestId, String[] reqStatus,
                                        String[] payStatus, String[] txnId, Context contax) {

        if (petId != null) petIdList.addAll(Arrays.asList(petId));
        if (petName != null) petNameList.addAll(Arrays.asList(petName));
        if (petBreed != null) petBreedList.addAll(Arrays.asList(petBreed));
        if (petAge != null) petAgeList.addAll(Arrays.asList(petAge));


        if (requestId != null) requestIdList.addAll(Arrays.asList(requestId));
        if (reqStatus != null) requestStatusList.addAll(Arrays.asList(reqStatus));
        if (payStatus != null) paymentStatusList.addAll(Arrays.asList(payStatus));
        if (txnId != null) transactionIdList.addAll(Arrays.asList(txnId));

        if (image != null) {
            for (byte[] b : image) {
                imageList.add(b);
            }
        }
        this.context = contax;
    }

    @NonNull
    @Override
    public MyviewHolderAdopter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_item_adoptionrequest_adopter, parent, false);
        return new MyviewHolderAdopter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyviewHolderAdopter holder, int position) {


        byte[] imgBytes = imageList.get(position);
        if (imgBytes != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.length);
            holder.img.setImageBitmap(bitmap);
        }

        holder.petNames.setText(petNameList.get(position));
        holder.petBreeds.setText(petBreedList.get(position));
        holder.petAges.setText("Age: " + petAgeList.get(position));

        String reqStatus = requestStatusList.get(position);
        holder.btnStatus.setText(reqStatus);

        if ("Accepted".equalsIgnoreCase(reqStatus)) {
            holder.btnStatus.setBackgroundColor(Color.GREEN);
            holder.cancelBtn.setVisibility(View.GONE);
        } else if ("Rejected".equalsIgnoreCase(reqStatus)) {
            holder.btnStatus.setBackgroundColor(Color.RED);
            holder.cancelBtn.setVisibility(View.VISIBLE);
        } else {
            holder.btnStatus.setBackgroundColor(Color.parseColor("#FFA500"));
            holder.cancelBtn.setVisibility(View.VISIBLE);
        }


        holder.payStatusTxt.setText("Payment: " + paymentStatusList.get(position));
        holder.txnIdTxt.setText("Txn ID: " + (transactionIdList.get(position) == null ? "N/A" : transactionIdList.get(position)));


//        holder.cancelBtn.setOnClickListener(view -> {
//            String pStatus = paymentStatusList.get(position);
//            String alertMsg = "Are you sure you want to cancel the request for " + petNameList.get(position) + "?";
//
//
//            if ("Paid".equalsIgnoreCase(pStatus)) {
//                alertMsg += "\n\nNote: Your payment has been received. Our team will process your refund within 2-3 business days.";
//            }
//
//            new AlertDialog.Builder(context)
//                    .setTitle("Cancel Adoption?")
//                    .setMessage(alertMsg)
//                    .setPositiveButton("Yes, Cancel", (d, w) -> {
//
//                        int reqId = Integer.parseInt(requestIdList.get(position));
//                        int pId = Integer.parseInt(petIdList.get(position));
//
//                        AppDBHelper dbHelper = new AppDBHelper(context);
//                        boolean deleted = dbHelper.cancelAdoptionRequest(reqId, pId);
//
//                        if (deleted) {
//
//                            if ("Paid".equalsIgnoreCase(pStatus)) {
//                                Toast.makeText(context, "Request Cancelled. Refund Initiated!", Toast.LENGTH_LONG).show();
//                            } else {
//                                Toast.makeText(context, "Request Cancelled Successfully", Toast.LENGTH_SHORT).show();
//                            }
//                            removeAt(position);
//                        } else {
//                            Toast.makeText(context, "Failed to cancel request", Toast.LENGTH_SHORT).show();
//                        }
//                    })
//                    .setNegativeButton("No", null)
//                    .show();
//        });
        holder.cancelBtn.setOnClickListener(view -> {
            String pStatus = paymentStatusList.get(position);
            String currentReqStatus = requestStatusList.get(position);
            String alertMsg = "Are you sure you want to cancel the request for " + petNameList.get(position) + "?";

            if ("Paid".equalsIgnoreCase(pStatus)) {
                alertMsg += "\n\nNote: Your payment has been received. Your refund will be initiated.";
            }

            new AlertDialog.Builder(context)
                    .setTitle("Cancel Adoption?")
                    .setMessage(alertMsg)
                    .setPositiveButton("Yes, Cancel", (d, w) -> {
                        int reqId = Integer.parseInt(requestIdList.get(position));

                        AppDBHelper dbHelper = new AppDBHelper(context);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();

                        android.content.ContentValues cv = new android.content.ContentValues();
                        cv.put("request_status", "Cancelled");

                        // --- REFUND LOGIC ---
                        if ("Paid".equalsIgnoreCase(pStatus)) {
                            // Jar paise bharle astil, tar delete nako karu, fakt status badla
                            cv.put("payment_status", "Refund Pending");

                            int rows = db.update("AdoptionRequests", cv, "request_id=?", new String[]{String.valueOf(reqId)});

                            if (rows > 0) {
                                Toast.makeText(context, "Refund process initiated!", Toast.LENGTH_LONG).show();
                                removeAt(position); // List madhun kadha, pan DB madhe data rahava
                            }
                        } else {

                            int rows = db.delete("AdoptionRequests", "request_id=?", new String[]{String.valueOf(reqId)});
                            if (rows > 0) {
                                Toast.makeText(context, "Request Cancelled Successfully", Toast.LENGTH_SHORT).show();
                                removeAt(position);
                            }
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void removeAt(int position) {
        petIdList.remove(position);
        imageList.remove(position);
        petNameList.remove(position);
        petBreedList.remove(position);
        petAgeList.remove(position);
        requestIdList.remove(position);
        requestStatusList.remove(position);
        paymentStatusList.remove(position);
        transactionIdList.remove(position);

        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount());
    }

    @Override
    public int getItemCount() {
        return petNameList.size();
    }

    class MyviewHolderAdopter extends RecyclerView.ViewHolder {
        ImageView img;
        TextView petNames, petBreeds, petAges, payStatusTxt, txnIdTxt;
        Button cancelBtn, btnStatus;

        public MyviewHolderAdopter(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.rv_petimgs);
            petNames = itemView.findViewById(R.id.rv_petname);
            petBreeds = itemView.findViewById(R.id.rv_petbreed);
            petAges = itemView.findViewById(R.id.rv_petage);
            cancelBtn = itemView.findViewById(R.id.rv_btnCancel);
            btnStatus = itemView.findViewById(R.id.status_Btn);


            payStatusTxt = itemView.findViewById(R.id.rv_payStatus);
            txnIdTxt = itemView.findViewById(R.id.rv_txnId);
        }
    }
}