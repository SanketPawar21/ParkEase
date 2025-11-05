package com.idealtech.parkease.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class A_HomeFragment extends Fragment {

    private TextView tvTotalParking, tvCurrentBooking, tvRegisteredUsers, tvTotalRevenue;
    private ListView recentBookingList;

    private DatabaseReference parkingRef, bookingsRef, usersRef;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public A_HomeFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_a__home, container, false);

        tvTotalParking = root.findViewById(R.id.tvTotalParking);
        tvCurrentBooking = root.findViewById(R.id.tvCurrentBooking);
        tvRegisteredUsers = root.findViewById(R.id.tvRegisteredUsers);
        tvTotalRevenue = root.findViewById(R.id.tvTotalRevenue);
       // recentBookingList = root.findViewById(R.id.R_List);

        parkingRef = FirebaseDatabase.getInstance().getReference("ParkingAreas");
        bookingsRef = FirebaseDatabase.getInstance().getReference("Bookings");
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        loadTotalParkingAreas();
        loadCurrentBookingsAndRevenue();
        loadRegisteredUsers();
        //loadRecentBooking();

        return root;
    }

    private void loadTotalParkingAreas() {
        parkingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int count = (int) snapshot.getChildrenCount();
                tvTotalParking.setText(String.valueOf(count));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadCurrentBookingsAndRevenue() {
        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int currentBookings = 0;
                int totalRevenue = 0;
                Date now = new Date();

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    for (DataSnapshot bookingSnap : userSnap.getChildren()) {
                        String dateTimeStr = bookingSnap.child("dateTime").getValue(String.class);
                        Integer amount = bookingSnap.child("amount").getValue(Integer.class);

                        if (amount != null) {
                            totalRevenue += amount;
                        }

                        if (dateTimeStr != null) {
                            try {
                                Date bookingDate = dateFormat.parse(dateTimeStr);
                                if (bookingDate != null && bookingDate.after(now)) {
                                    currentBookings++;
                                }
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                tvCurrentBooking.setText(String.valueOf(currentBookings));
                tvTotalRevenue.setText("₹" + totalRevenue);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadRegisteredUsers() {
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int count = 0;
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String role = userSnap.child("role").getValue(String.class);
                    if ("user".equalsIgnoreCase(role)) {
                        count++;
                    }
                }
                tvRegisteredUsers.setText(String.valueOf(count));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
/*
    private void loadRecentBooking() {
        bookingsRef.limitToLast(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<HashMap<String, String>> data = new ArrayList<>();

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    for (DataSnapshot bookingSnap : userSnap.getChildren()) {
                        String city = bookingSnap.child("city").getValue(String.class);
                        String address = bookingSnap.child("parkingAddress").getValue(String.class);
                        String vehicle = bookingSnap.child("vehicle").getValue(String.class);
                        String dateTime = bookingSnap.child("dateTime").getValue(String.class);
                        String amount = String.valueOf(bookingSnap.child("amount").getValue(Integer.class));

                        HashMap<String, String> map = new HashMap<>();
                        map.put("line1", "City: " + city);
                        map.put("line2", "Address: " + address);
                        map.put("line3", "Vehicle: " + vehicle);
                        map.put("line4", "Date: " + dateTime + " | Amount: ₹" + amount);

                        data.add(map);
                    }
                }

                SimpleAdapter adapter = new SimpleAdapter(
                        getContext(),
                        data,
                        android.R.layout.simple_list_item_2,
                        new String[]{"line1", "line4"},
                        new int[]{android.R.id.text1, android.R.id.text2}
                );
                recentBookingList.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

 */
}
