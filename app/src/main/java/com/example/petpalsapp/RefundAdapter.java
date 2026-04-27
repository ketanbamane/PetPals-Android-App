package com.example.petpalsapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class RefundAdapter extends RecyclerView.Adapter<RefundAdapter.RefundViewHolder> {

    private Context context;
    private Cursor cursor;

    public RefundAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public RefundViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_refund, parent, false);
        return new RefundViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RefundViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        // 1. Database madhun data kadha
        String petName = cursor.getString(cursor.getColumnIndexOrThrow("petName"));
        String amount = cursor.getString(cursor.getColumnIndexOrThrow("petPrice"));
        String tid = cursor.getString(cursor.getColumnIndexOrThrow("transaction_id"));
        String status = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));

        // 2. UI var set kara
        holder.tvPetName.setText("Pet: " + petName);
        holder.tvAmount.setText("₹ " + amount);
        holder.tvTID.setText("TXN ID: " + (tid != null ? tid : "N/A"));
        holder.tvStatus.setText(status);

        // 3. Status pramane color badla (Optional)
        if (status.equalsIgnoreCase("Refund Processed")) {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_green_dark);
        } else {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_orange_dark);
        }
        // Inside RefundAdapter -> onBindViewHolder
        holder.btnProcessRefund.setVisibility(View.VISIBLE); // Shelter aahe mhanun visible
        holder.btnProcessRefund.setOnClickListener(v -> {
            int reqId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));

            // 1. Ek Dummy Loading dakhva (Asa vatl pahije ki payment chalu ahe)
            android.app.ProgressDialog pd = new android.app.ProgressDialog(context);
            pd.setMessage("Initiating Refund of ₹" + amount + "...");
            pd.setCancelable(false);
            pd.show();

            // 2. 2 Second thamba ani mag success kara (Simulation)
            new android.os.Handler().postDelayed(() -> {
                pd.dismiss();

                // Database Update Logic
                SQLiteDatabase db = new AppDBHelper(context).getWritableDatabase();
                android.content.ContentValues cv = new android.content.ContentValues();
                cv.put("payment_status", "Refund Processed");

                int res = db.update("AdoptionRequests", cv, "request_id=?", new String[]{String.valueOf(reqId)});

                if (res > 0) {
                    Toast.makeText(context, "Refund of ₹" + amount + " Successfully Processed!", Toast.LENGTH_LONG).show();

                    // UI refresh karnyathi (Jar swapCursor vaprat asshil tar)
                    // notifyDataSetChanged();
                } else {
                    Toast.makeText(context, "Database Error!", Toast.LENGTH_SHORT).show();
                }
            }, 2000); // 2000ms = 2 seconds delay
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    // Cursor update karnyathi (Jar garaj padli tar)
    public void swapCursor(Cursor newCursor) {
        if (cursor != null) cursor.close();
        cursor = newCursor;
        if (newCursor != null) notifyDataSetChanged();
    }

    public static class RefundViewHolder extends RecyclerView.ViewHolder {
        TextView tvPetName, tvAmount, tvTID, tvStatus;
        Button btnProcessRefund;


        public RefundViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPetName = itemView.findViewById(R.id.refundPetName);
            tvAmount = itemView.findViewById(R.id.refundAmount);
            tvTID = itemView.findViewById(R.id.refundTID);
            tvStatus = itemView.findViewById(R.id.refundStatus);
            btnProcessRefund = itemView.findViewById(R.id.btnProcessRefunds);
        }
    }
}