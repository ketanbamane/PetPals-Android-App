package com.example.petpalsapp;

import static android.widget.Toast.LENGTH_SHORT;
import android.content.Context;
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

public class AdopterRequestCheckAdapter extends RecyclerView.Adapter<AdopterRequestCheckAdapter.MyViewHolder> {

    private final ArrayList<String> petIdList = new ArrayList<>();
    private final ArrayList<byte[]> imageList = new ArrayList<>();
    private final ArrayList<String> petNameList = new ArrayList<>();
    private final ArrayList<String> petBreedList = new ArrayList<>();
    private final ArrayList<String> petAgeList = new ArrayList<>();

    // Request & Adopter Data
    private final ArrayList<String> requestIdList = new ArrayList<>();
    private final ArrayList<String> adopterNameList = new ArrayList<>();
    private final ArrayList<String> adopterMobileList = new ArrayList<>();
    private final ArrayList<String> shelterLocationList = new ArrayList<>();
    private final ArrayList<String> requestStatusList = new ArrayList<>();
    private final ArrayList<String> paymentStatusList = new ArrayList<>();
    private final ArrayList<String> transactionIdList = new ArrayList<>();

    private final Context context;

    public AdopterRequestCheckAdapter(String[] petId, byte[][] image, String[] petName, String[] petAge,
                                      String[] petBreed, String[] requestId, String[] adopterName,
                                      String[] adopterMobile, String[] shelterLocations,
                                      String[] reqStatus, String[] payStatus, String[] txnId,
                                      Context context) {

        if (petId != null) petIdList.addAll(Arrays.asList(petId));
        if (petName != null) petNameList.addAll(Arrays.asList(petName));
        if (petBreed != null) petBreedList.addAll(Arrays.asList(petBreed));
        if (petAge != null) petAgeList.addAll(Arrays.asList(petAge));

        if (requestId != null) requestIdList.addAll(Arrays.asList(requestId));
        if (adopterName != null) adopterNameList.addAll(Arrays.asList(adopterName));
        if (adopterMobile != null) adopterMobileList.addAll(Arrays.asList(adopterMobile));
        if (shelterLocations != null) shelterLocationList.addAll(Arrays.asList(shelterLocations));
        if (reqStatus != null) requestStatusList.addAll(Arrays.asList(reqStatus));
        if (payStatus != null) paymentStatusList.addAll(Arrays.asList(payStatus));
        if (txnId != null) transactionIdList.addAll(Arrays.asList(txnId));

        if (image != null) {
            for (byte[] b : image) imageList.add(b);
        }
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.requestchecker, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        String name = petNameList.get(position);
        String username = adopterNameList.get(position);
        String mobile = adopterMobileList.get(position);
        String location = shelterLocationList.get(position);
        String rStatus = requestStatusList.get(position);
        String pStatus = paymentStatusList.get(position);
        int pId = Integer.parseInt(petIdList.get(position));
        int rId = Integer.parseInt(requestIdList.get(position));


        holder.petNames.setText(name);
        holder.petBreeds.setText(petBreedList.get(position));
        holder.adopterName.setText(username);
        holder.adopterMobile.setText(mobile);
        holder.payStatusTxt.setText("Payment: " + pStatus);
        holder.txnIdTxt.setText("Txn ID: " + (transactionIdList.get(position) == null ? "N/A" : transactionIdList.get(position)));


        byte[] imgBytes = imageList.get(position);
        if (imgBytes != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.length);
            holder.img.setImageBitmap(bitmap);
        }

        if ("Paid".equalsIgnoreCase(pStatus)) {
            holder.cancelBtn.setVisibility(View.GONE);
        }

        if ("Accepted".equalsIgnoreCase(rStatus)) {
            holder.acceptButton.setText("Responded");
            holder.acceptButton.setEnabled(false);
            holder.acceptButton.setBackgroundColor(Color.GRAY);
            holder.adoptionBtn.setVisibility(View.VISIBLE);
        } else {
            holder.acceptButton.setText("Accept");
            holder.acceptButton.setEnabled(true);
            holder.acceptButton.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
            holder.adoptionBtn.setVisibility(View.GONE);
        }


        holder.acceptButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Accept Adoption?")
                    .setMessage("Accept " + name + " for Adopting by " + username + "?")
                    .setPositiveButton("Accept Adoption", (d, w) -> {
                        AppDBHelper db = new AppDBHelper(context);

                        if(db.updateRequestStatus(rId, pId, "Accepted")) {
                            String msg = "Congrats, " + username +
                                    "Your adoption request for " + name + " has been accepted." +
                                    "Shelter Location: " + location;

                            SentMessageClass.SentMessage(mobile, msg);
                            Toast.makeText(context, "Request Accepted & SMS Sent", LENGTH_SHORT).show();

                            requestStatusList.set(position, "Accepted");
                            notifyItemChanged(position);
                        }
                    }).setNegativeButton("Cancel", null).show();
        });


        holder.cancelBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Reject Request?")
                    .setMessage("This will remove the request and make the pet Available.")
                    .setPositiveButton("Reject", (d, w) -> {
                        AppDBHelper db = new AppDBHelper(context);
                        if(db.cancelAdoptionRequest(rId, pId)) {
                            String msg = "Sorry " + username + ", your adoption request for " + name + " has \nbeen cancelled.";
                            SentMessageClass.SentMessage(mobile, msg);
                            Toast.makeText(context, "Request Rejected", LENGTH_SHORT).show();
                            removeAt(position);
                        }
                    }).setNegativeButton("No", null).show();
        });


        holder.adoptionBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Complete Handover?")
                    .setMessage("Mark this pet as permanently Adopted?")
                    .setPositiveButton("Handover Done", (d, w) -> {
                        AppDBHelper db = new AppDBHelper(context);
                        if(db.markAsAdopted(pId)) {
                            Toast.makeText(context, "Adoption Process Completed!", LENGTH_SHORT).show();
                            removeAt(position);
                        }
                    }).setNegativeButton("Cancel", null).show();
        });
    }

    private void removeAt(int position) {
        petIdList.remove(position);
        imageList.remove(position);
        petNameList.remove(position);
        petBreedList.remove(position);
        petAgeList.remove(position);
        requestIdList.remove(position);
        adopterNameList.remove(position);
        adopterMobileList.remove(position);
        shelterLocationList.remove(position);
        requestStatusList.remove(position);
        paymentStatusList.remove(position);
        transactionIdList.remove(position);

        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount());
    }

    @Override
    public int getItemCount() { return petNameList.size(); }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView petNames, petBreeds, adopterName, adopterMobile, payStatusTxt, txnIdTxt;
        Button cancelBtn, adoptionBtn, acceptButton;
        ImageView img;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            petNames = itemView.findViewById(R.id.rv_petname);
            petBreeds = itemView.findViewById(R.id.rv_petbreed);
            adopterName = itemView.findViewById(R.id.rc_adopterName);
            adopterMobile = itemView.findViewById(R.id.rc_adopterMobile);
            payStatusTxt = itemView.findViewById(R.id.rc_paymentStatus);
            txnIdTxt = itemView.findViewById(R.id.rc_transactionId);
            cancelBtn = itemView.findViewById(R.id.rv_btnCancel);
            adoptionBtn = itemView.findViewById(R.id.rv_btnAdopted);
            acceptButton = itemView.findViewById(R.id.status_Btn);
            img = itemView.findViewById(R.id.rv_petimgs);
        }
    }
}