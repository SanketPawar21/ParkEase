package com.idealtech.parkease.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.idealtech.parkease.Model.BookingModel;

import java.util.ArrayList;

public class R_BookingAdapter extends RecyclerView.Adapter<R_BookingAdapter.ViewHolder> {
    private ArrayList<BookingModel> bookings;

    public R_BookingAdapter(ArrayList<BookingModel> bookings) {
        this.bookings = bookings;
    }

    public void updateData(ArrayList<BookingModel> newBookings) {
        bookings = newBookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        holder.title.setText(booking.getParkingAddress());
        holder.subtitle.setText(booking.getDateTime() + " | ₹" + booking.getAmount());
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
