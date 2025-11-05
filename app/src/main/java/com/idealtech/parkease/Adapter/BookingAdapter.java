package com.idealtech.parkease.Adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.idealtech.parkease.Model.Booking;
import com.idealtech.parkease.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private ArrayList<Booking> bookingList;
    private ArrayList<Booking> bookingListFull;

    public BookingAdapter(ArrayList<Booking> bookingList) {
        this.bookingList = bookingList;
        this.bookingListFull = new ArrayList<>(bookingList);
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        // Sort latest bookings first
        Collections.sort(bookingList, (b1, b2) -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            try {
                Date d1 = sdf.parse(b1.getDateTime());
                Date d2 = sdf.parse(b2.getDateTime());
                return d2.compareTo(d1);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            return 0;
        });

        Booking booking = bookingList.get(position);

        holder.tvSerial.setText("#" + String.format("%02d", position + 1));
        holder.tvVehicle.setText(booking.getVehicle());
        holder.tvParkingAddress.setText(booking.getParkingAddress());
        holder.tvDateTime.setText(booking.getDateTime());
        holder.paymentStatus.setText(booking.getPaymentStatus());
        holder.tvDuration.setText("Duration: " + booking.getDuration() + " Hours");
        holder.tvAmount.setText("Total: ₹" + booking.getAmount());

        // Determine current booking status
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        try {
            Date bookingDate = sdf.parse(booking.getDateTime());
            if (bookingDate != null) {
                long start = bookingDate.getTime();
                long end = start + (booking.getDuration() * 60L * 60L * 1000L);
                long now = System.currentTimeMillis();

                if ("Exit".equalsIgnoreCase(booking.getRemark())) {
                    // Already exited
                    holder.tvStatus.setText("Exited");
                    holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(android.R.color.holo_red_dark));
                    holder.exitBtn.setVisibility(View.GONE);
                } else if (now < start) {
                    // Upcoming
                    holder.tvStatus.setText("Upcoming");
                    holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(android.R.color.holo_orange_dark));
                    holder.exitBtn.setVisibility(View.GONE);
                } else if (now >= start && now <= end) {
                    // Live booking
                    holder.tvStatus.setText("Live");
                    holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(android.R.color.holo_blue_dark));
                    holder.exitBtn.setVisibility(View.VISIBLE);
                } else {
                    // Completed
                    holder.tvStatus.setText("Completed");
                    holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(android.R.color.holo_green_dark));
                    holder.exitBtn.setVisibility(View.GONE);
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // Exit button click
        holder.exitBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Exit Parking")
                    .setMessage("Are you sure you want to Exit From Parking Before Parking Hours...?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings");
                        if (booking.getUserId() != null && booking.getBookingId() != null) {
                            // Update Firebase
                            ref.child(booking.getUserId())
                                    .child(booking.getBookingId())
                                    .child("remark")
                                    .setValue("Exit")
                                    .addOnSuccessListener(aVoid -> {
                                        // Update local object immediately
                                        booking.setRemark("Exit");
                                        holder.exitBtn.setVisibility(View.GONE);
                                        holder.tvStatus.setText("Exited");
                                        holder.tvStatus.setTextColor(v.getResources().getColor(android.R.color.holo_red_dark));
                                    });
                        } else {
                            // Fallback search by matching unique fields
                            ref.get().addOnSuccessListener(snapshot -> {
                                for (DataSnapshot userSnap : snapshot.getChildren()) {
                                    String userId = userSnap.getKey();
                                    for (DataSnapshot bookingSnap : userSnap.getChildren()) {
                                        Booking b = bookingSnap.getValue(Booking.class);
                                        if (b != null
                                                && b.getParkingAddress().equals(booking.getParkingAddress())
                                                && b.getDateTime().equals(booking.getDateTime())
                                                && b.getVehicle().equals(booking.getVehicle())) {

                                            String bookingId = bookingSnap.getKey();

                                            ref.child(userId)
                                                    .child(bookingId)
                                                    .child("remark")
                                                    .setValue("Exit")
                                                    .addOnSuccessListener(aVoid -> {
                                                        booking.setRemark("Exit");
                                                        holder.exitBtn.setVisibility(View.GONE);
                                                        holder.tvStatus.setText("Exited");
                                                        holder.tvStatus.setTextColor(v.getResources().getColor(android.R.color.holo_red_dark));
                                                    });
                                            return;
                                        }
                                    }
                                }
                            });
                        }

                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public void filter(String text) {
        bookingList.clear();
        if (text == null || text.trim().isEmpty()) {
            bookingList.addAll(bookingListFull);
        } else {
            text = text.toLowerCase();
            for (Booking b : bookingListFull) {
                if ((b.getParkingAddress() != null && b.getParkingAddress().toLowerCase().contains(text)) ||
                        (b.getDateTime() != null && b.getDateTime().toLowerCase().contains(text))) {
                    bookingList.add(b);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvSerial, tvVehicle, tvParkingAddress, tvDateTime, tvDuration, tvAmount, paymentStatus, tvStatus;
        AppCompatButton exitBtn;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSerial = itemView.findViewById(R.id.tvSerial);
            tvVehicle = itemView.findViewById(R.id.tvVehicle);
            tvParkingAddress = itemView.findViewById(R.id.tvParkingAddress);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            paymentStatus = itemView.findViewById(R.id.paymentStatus);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            exitBtn = itemView.findViewById(R.id.Exitbtn);
        }
    }
}
