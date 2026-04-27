package com.example.petpalsapp;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

public class SearchVetAdapter extends RecyclerView.Adapter<SearchVetAdapter.MyViewHolder> {

   //// drName,location,close, open, specialist,clinic,vetName,image
    String[]drName;
    String[]location;
    String []close;
    String []open;
    String []specialist;
    String []clinic;
    String []vetName;
    byte[][]image;

    String Logedname;


    SearchVetAdapter(String Logedname,byte[][]image,String[]drName,String[]location,String []close,String
            []open,String []specialist,String []clinic,String []vetName){

        this.image=image;
        this.drName=drName;
        this.location=location;
        this.close=close;
        this.open=open;
        this.specialist=specialist;
        this.clinic=clinic;
        this.vetName=vetName;
        this.Logedname=Logedname;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_vets_search, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        if(image[position]!=null) {
            holder.profilePic.setImageBitmap(BitmapFactory.decodeByteArray(image[position], 0, image[position].length));
        }else{
            holder.profilePic.setImageResource(R.drawable.gallery);
        }
        holder.VetName.setText(drName[position]);
        holder.CenterName.setText(clinic[position]);
        holder.CenterLocation.setText(location[position]);
        holder.Timing.setText(open[position]+"-"+close[position]);
        holder.txtspecialist.setText(specialist[position]);

        holder.BookAppointment.setOnClickListener(v -> {

            FragmentManager fm =
                    ((AppCompatActivity) v.getContext())
                            .getSupportFragmentManager();

            BookAppointment dialog = new BookAppointment();

            Bundle bundle = new Bundle();
            bundle.putString("vetName", vetName[position]);
            bundle.putString("drName", drName[position]);
            bundle.putString("clinicName", clinic[position]);
            bundle.putString("specialist", specialist[position]);
            bundle.putString("opening",open[position]);
            bundle.putString("closing",close[position]);
            bundle.putString("username", Logedname);
            bundle.putByteArray("image", image[position]);


            dialog.setArguments(bundle);

            dialog.show(fm, "BookAppointment");
        });

    }

    @Override
    public int getItemCount() {

        return vetName.length;
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
      ImageView profilePic;
      Button BookAppointment;
      TextView VetName,CenterName,CenterLocation,Timing,txtspecialist;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profilePic=itemView.findViewById(R.id.dp);
            BookAppointment=itemView.findViewById(R.id.btnAppointment);
            VetName=itemView.findViewById(R.id.drName);
            CenterName=itemView.findViewById(R.id.centerName);
            CenterLocation=itemView.findViewById(R.id.centerLocation);
            Timing=itemView.findViewById(R.id.Timing);
            txtspecialist=itemView.findViewById(R.id.specialist_txt);
        }
    }
}
