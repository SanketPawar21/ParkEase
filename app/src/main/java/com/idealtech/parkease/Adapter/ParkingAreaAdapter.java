package com.idealtech.parkease.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.idealtech.parkease.Model.ParkingArea;
import com.idealtech.parkease.R;

import java.util.ArrayList;

public class ParkingAreaAdapter extends RecyclerView.Adapter<ParkingAreaAdapter.ViewHolder> {
    private Context context;
    private ArrayList<ParkingArea> parkingAreas;

    // ✅ Updated constructor with context
    public ParkingAreaAdapter(Context context, ArrayList<ParkingArea> parkingAreas) {
        this.context = context;
        this.parkingAreas = parkingAreas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_parking_area, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ParkingArea area = parkingAreas.get(position);

        holder.tvParkingName.setText(area.getName());
        holder.tvParkingAddress.setText(area.getAddress());
        holder.tvCarCharges.setText("Car Charges: ₹" + area.getCarCharges());
        holder.tvBikeCharges.setText("Bike Charges: ₹" + area.getBikeCharges());
        holder.tvSlots.setText("Slots: " + area.getSlots());

        // ✅ Delete button with confirmation dialog
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Parking Area")
                    .setMessage("Are you sure you want to delete this parking area?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (area.getParkingId() != null) {
                            FirebaseDatabase.getInstance().getReference("ParkingAreas")
                                    .child(area.getParkingId())
                                    .removeValue()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(context, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                                        parkingAreas.remove(holder.getAdapterPosition());
                                        notifyItemRemoved(holder.getAdapterPosition());
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        } else {
                            Toast.makeText(context, "Error: Missing Parking ID", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return parkingAreas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvParkingName, tvParkingAddress, tvCarCharges, tvBikeCharges, tvSlots;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvParkingName = itemView.findViewById(R.id.tvParkingName);
            tvParkingAddress = itemView.findViewById(R.id.tvParkingAddress);
            tvCarCharges = itemView.findViewById(R.id.tvCarCharges);
            tvBikeCharges = itemView.findViewById(R.id.tvBikeCharges);
            tvSlots = itemView.findViewById(R.id.tvSlots);
            btnDelete = itemView.findViewById(R.id.btnDeleteParking);
        }
    }
}
