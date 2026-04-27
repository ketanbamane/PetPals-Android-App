package com.example.petpalsapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MyAdopterAdoption extends RecyclerView.Adapter<MyAdopterAdoption.MyviewHolder> {

    interface FormOpener {
        void openForm(String petId, String petName,String upiId,String holdername,String prtPrice);
    }

    ArrayList<String> petId, petName, petBreed, petAge, petDescribe, location, adoptionStatus, petPrice, upiId, holderName;
    ArrayList<byte[]> image;
    String Logeduser;
    Context context;
    FormOpener formOpener;

    public MyAdopterAdoption(ArrayList<String> petId, ArrayList<byte[]> image, ArrayList<String> petName,
                             ArrayList<String> petBreed, ArrayList<String> petAge, ArrayList<String> describe,
                             ArrayList<String> location, ArrayList<String> adoptionStatus,
                             ArrayList<String> petPrice, ArrayList<String> upiId, ArrayList<String> holderName,
                             String Logeduser, Context context, FormOpener formOpener) {
        this.petId = petId;
        this.image = image;
        this.petName = petName;
        this.petBreed = petBreed;
        this.petAge = petAge;
        this.petDescribe = describe;
        this.location = location;
        this.adoptionStatus = adoptionStatus;
        this.petPrice = petPrice;
        this.upiId = upiId;
        this.holderName = holderName;
        this.Logeduser = Logeduser;
        this.context = context;
        this.formOpener = formOpener;
    }

    @NonNull
    @Override
    public MyviewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recyclerview_item_adopter, parent, false);
        return new MyviewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyviewHolder holder, int position) {
        if (image.get(position) != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image.get(position), 0, image.get(position).length);
            holder.img.setImageBitmap(bitmap);
        }

        holder.petNames.setText(petName.get(position));
        holder.petBreeds.setText(petBreed.get(position));
        holder.petAges.setText(petAge.get(position));
        holder.petDescribes.setText(petDescribe.get(position));
        holder.petLocations.setText(location.get(position));

        // --- PRICE DISPLAY ---
          holder.petPrices.setText("Price: ₹" + petPrice.get(position));

        // Note: Payment screen sathi upiId.get(position) aani holderName.get(position) use karta yetil.

        String status = adoptionStatus.get(position);
        if (status.equalsIgnoreCase("Pending")) {
            holder.adoptBtn.setText("Adopted");
            holder.adoptBtn.setEnabled(false);
            holder.adoptBtn.setAlpha(0.5f);
        } else {
            holder.adoptBtn.setText("Adopt Now");
            holder.adoptBtn.setEnabled(true);
            holder.adoptBtn.setAlpha(1.0f);
        }

        holder.adoptBtn.setOnClickListener(v -> {
            formOpener.openForm(petId.get(position), petName.get(position), upiId.get(position), holderName.get(position),petPrice.get(position));
        });

        // --- LIKE LOGIC ---
        AppDBHelper DB = new AppDBHelper(context);
        boolean alreadyLiked = DB.isLiked(Integer.parseInt(petId.get(position)), Logeduser);

        if (alreadyLiked) {
            holder.LikeBtn.setImageResource(R.drawable.petlikebtn);
            holder.LikeBtn.setBackgroundResource(R.drawable.circle_like_bg);
        } else {
            holder.LikeBtn.setImageResource(R.drawable.unlikebtn);
            holder.LikeBtn.setBackgroundResource(R.drawable.circle_white_bg);
        }

        holder.LikeBtn.setOnClickListener(view -> {
            int id = Integer.parseInt(petId.get(position));
            if (DB.isLiked(id, Logeduser)) {
                DB.doUnlikePost(id, Logeduser);
                holder.LikeBtn.setImageResource(R.drawable.unlikebtn);
                holder.LikeBtn.setBackgroundResource(R.drawable.circle_white_bg);
            } else {
                DB.doLikePost(id, Logeduser);
                holder.LikeBtn.setImageResource(R.drawable.petlikebtn);
                holder.LikeBtn.setBackgroundResource(R.drawable.circle_like_bg);
            }
        });
    }

    @Override
    public int getItemCount() {
        return petName.size();
    }

    class MyviewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        ImageButton LikeBtn;
        TextView petNames, petBreeds, petAges, petDescribes, petLocations, petPrices;
        Button adoptBtn;

        public MyviewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.ad_IMG);
            petNames = itemView.findViewById(R.id.ad_petName);
            petBreeds = itemView.findViewById(R.id.ad_petBreed);
            petAges = itemView.findViewById(R.id.ad_petAge);
            petDescribes = itemView.findViewById(R.id.ad_petDescription);
            petLocations = itemView.findViewById(R.id.ad_petLocation);
           petPrices = itemView.findViewById(R.id.ad_petPrice);
            adoptBtn = itemView.findViewById(R.id.ad_AdoptionBtn);
            LikeBtn = itemView.findViewById(R.id.likeBtn);
        }
    }
}