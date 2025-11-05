package com.idealtech.parkease.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.idealtech.parkease.Model.BookingList;
import com.idealtech.parkease.R;

import java.util.ArrayList;
import java.util.List;

public class BookingListAdapter extends RecyclerView.Adapter<BookingListAdapter.BookingViewHolder> {

    private Context context;
    private List<BookingList> bookingList;
    private List<BookingList> bookingListFull; // For search

    public BookingListAdapter(Context context, List<BookingList> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
        this.bookingListFull = new ArrayList<>(); // Start empty
    }

    // ✅ Update full list after Firebase data is loaded
    public void updateFullList(List<BookingList> fullList) {
        bookingListFull.clear();
        bookingListFull.addAll(fullList);
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bookinglist, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingList booking = bookingList.get(position);
        holder.tvUserName.setText(booking.getUserName());
        holder.tvMobile.setText(booking.getUserMobile());
        holder.tvVehicle.setText(booking.getVehicle());
        holder.tvParking.setText(booking.getParkingAddress());
        holder.tvCity.setText(booking.getCity());
        holder.tvDateTime.setText(booking.getDateTime());
        holder.tvDuration.setText("Duration: " + booking.getDuration() + "h");
        holder.tvAmount.setText("₹" + booking.getAmount());
        holder.tvPaymentStatus.setText(booking.getPaymentStatus());
        holder.Remark.setText(booking.getRemark());
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvMobile, tvVehicle, tvParking, tvCity, tvDateTime, tvDuration, tvAmount, Remark, tvPaymentStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            tvVehicle = itemView.findViewById(R.id.tvVehicle);
            tvParking = itemView.findViewById(R.id.tvParking);
            tvCity = itemView.findViewById(R.id.tvCity);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvPaymentStatus = itemView.findViewById(R.id.tvPaymentStatus);
            Remark = itemView.findViewById(R.id.Remark);
        }
    }

    // Filter by name or parking
    public void filter(String query) {
        query = query.toLowerCase();
        bookingList.clear();
        if (query.isEmpty()) {
            bookingList.addAll(bookingListFull);
        } else {
            for (BookingList booking : bookingListFull) {
                if (booking.getUserName().toLowerCase().contains(query) ||
                        booking.getParkingAddress().toLowerCase().contains(query)) {
                    bookingList.add(booking);
                }
            }
        }
        notifyDataSetChanged();
    }
}
