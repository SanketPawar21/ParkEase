package com.idealtech.parkease.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.Adapter.BookingAdapter;
import com.idealtech.parkease.Model.Booking;
import com.idealtech.parkease.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

public class U_HistoryFragment extends Fragment {

    private RecyclerView rvBookings;
    private BookingAdapter adapter;
    private ArrayList<Booking> bookingList = new ArrayList<>();
    private DatabaseReference dbRef;
    private FirebaseAuth mAuth;
    private SearchView searchViewBooking;

    public U_HistoryFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_u__history, container, false);

        rvBookings = view.findViewById(R.id.rvBookings);
        searchViewBooking = view.findViewById(R.id.searchViewBooking);

        rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookingAdapter(bookingList);
        rvBookings.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference()
                .child("Bookings").child(mAuth.getCurrentUser().getUid());

        loadBookings();

        searchViewBooking.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        return view;
    }

    private void loadBookings() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Booking booking = ds.getValue(Booking.class);
                    if (booking != null) {
                        booking.setBookingId(ds.getKey()); // Store key
                        bookingList.add(booking);
                    }
                }

                // Sort bookings descending (newest first)
                Collections.sort(bookingList, new Comparator<Booking>() {
                    final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

                    @Override
                    public int compare(Booking o1, Booking o2) {
                        try {
                            return sdf.parse(o2.getDateTime()).compareTo(sdf.parse(o1.getDateTime()));
                        } catch (ParseException e) {
                            return 0;
                        }
                    }
                });

                // Assign serial numbers (#01, #02…)
                for (int i = 0; i < bookingList.size(); i++) {
                    bookingList.get(i).setSerialNumber(String.format(Locale.getDefault(), "%02d", i + 1));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
