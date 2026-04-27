package com.example.petpalsapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

public class MyAdoptorShelter extends RecyclerView.Adapter<MyAdoptorShelter.MyViewHolder> {

    // ArrayList vaprun data manage kela
    ArrayList<String> petId, petName, petBreed, petAge, petDescribe, status, petLocation, petType, petGender, petPrice;
    ArrayList<byte[]> image;

    Context context;
    OnUpdateClickListener updateClickListener;

    public interface OnUpdateClickListener {
        void onUpdateClick(int position);
    }

    public MyAdoptorShelter(ArrayList<String> petId, ArrayList<byte[]> image, ArrayList<String> petName,
                            ArrayList<String> petBreed, ArrayList<String> petAge, ArrayList<String> describe,
                            ArrayList<String> status, ArrayList<String> petLocation, ArrayList<String> petType,
                            ArrayList<String> petGender, ArrayList<String> petPrice, Context context,
                            OnUpdateClickListener updateClickListener) {
        this.petId = petId;
        this.image = image;
        this.petName = petName;
        this.petBreed = petBreed;
        this.petAge = petAge;
        this.petDescribe = describe;
        this.status = status;
        this.petLocation = petLocation;
        this.petType = petType;
        this.petGender = petGender;
        this.petPrice = petPrice;
        this.context = context;
        this.updateClickListener = updateClickListener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_item_shelter, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        if (image.get(position) != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image.get(position), 0, image.get(position).length);
            holder.img.setImageBitmap(bitmap);
        }

        holder.petNames.setText(petName.get(position));
        holder.petBreeds.setText(petBreed.get(position));
        holder.petAges.setText(petAge.get(position));
        holder.petDescribes.setText(petDescribe.get(position));

        String adopStatus = status.get(position);

        // Status pramane button update
        if (adopStatus.equalsIgnoreCase("Adopted")) {
            holder.adoptBtn.setText("Adopted");
            holder.adoptBtn.setEnabled(false);
            holder.adoptBtn.setAlpha(0.5f);
            holder.updateBtn.setEnabled(false);
        } else {
            holder.adoptBtn.setText("Mark Adopted");
            holder.adoptBtn.setEnabled(true);
            holder.adoptBtn.setAlpha(1.0f);
            holder.updateBtn.setEnabled(true);
        }

        holder.updateBtn.setOnClickListener(v -> {
            if (updateClickListener != null) updateClickListener.onUpdateClick(position);
        });

        holder.adoptBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Change Status")
                    .setMessage("Is " + petName.get(position) + " adopted?")
                    .setPositiveButton("Yes", (d, w) -> {
                        AppDBHelper db = new AppDBHelper(context);
                        if (db.updatePetStatus(Integer.parseInt(petId.get(position)), "Adopted")) {
                            status.set(position, "Adopted"); // ArrayList update keli
                            notifyItemChanged(position); // Fakt toh item refresh kela
                            CustomInfoMsg.showMessage(context, "Status Updated!");
                        }
                    })
                    .setNegativeButton("No", null).show();
        });

        holder.deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Pet")
                    .setMessage("Remove " + petName.get(position) + " permanently?")
                    .setPositiveButton("Delete", (d, w) -> {
                        AppDBHelper db = new AppDBHelper(context);
                        if (db.deletePet(Integer.parseInt(petId.get(position)))) {
                            removeItem(position); // ArrayList madhun item kadhun takla
                            Toast.makeText(context, "Pet deleted", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null).show();
        });
    }

    // List madhun data remove karnyachi method
    private void removeItem(int position) {
        petId.remove(position);
        image.remove(position);
        petName.remove(position);
        petBreed.remove(position);
        petAge.remove(position);
        petDescribe.remove(position);
        status.remove(position);
        petLocation.remove(position);
        petType.remove(position);
        petGender.remove(position);
        petPrice.remove(position);

        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount());
    }

    @Override
    public int getItemCount() { return petName.size(); }

    class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView petNames, petBreeds, petAges, petDescribes;
        Button adoptBtn, deleteBtn, updateBtn;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.rv_IMG);
            petNames = itemView.findViewById(R.id.rv_petName);
            petBreeds = itemView.findViewById(R.id.rv_petBreed);
            petAges = itemView.findViewById(R.id.rv_petAge);
            petDescribes = itemView.findViewById(R.id.rv_petDescription);
            adoptBtn = itemView.findViewById(R.id.rv_AdoptionBtn);
            deleteBtn = itemView.findViewById(R.id.rv_ListingDeleteBtn);
            updateBtn = itemView.findViewById(R.id.rv_ListingUpdateBtn);
        }
    }
}