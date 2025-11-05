package com.idealtech.parkease.Fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ParkingSlotsFragment extends Fragment {

    private Spinner spinnerParkingArea;
    private GridLayout gridParkingSlots;
    private DatabaseReference dbRef, dbRefBookings;

    private List<String> parkingAreaNames = new ArrayList<>();
    private List<Integer> parkingSlotCounts = new ArrayList<>();

    public ParkingSlotsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_parking_slots, container, false);

        spinnerParkingArea = view.findViewById(R.id.spinnerParkingArea);
        gridParkingSlots = view.findViewById(R.id.gridParkingSlots);

        dbRef = FirebaseDatabase.getInstance().getReference();
        dbRefBookings = FirebaseDatabase.getInstance().getReference().child("Bookings");

        loadParkingAreas();

        spinnerParkingArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedParking = parkingAreaNames.get(position);
                int totalSlots = parkingSlotCounts.get(position);
                loadParkingSlots(selectedParking, totalSlots);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }

    private void loadParkingAreas() {
        dbRef.child("ParkingAreas").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                parkingAreaNames.clear();
                parkingSlotCounts.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String name = ds.child("name").getValue(String.class);
                    Long slotsLong = ds.child("slots").getValue(Long.class);
                    int totalSlots = (slotsLong != null) ? slotsLong.intValue() : 0;

                    if (name != null && totalSlots > 0) {
                        parkingAreaNames.add(name);
                        parkingSlotCounts.add(totalSlots);
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item, parkingAreaNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerParkingArea.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Failed to load parking areas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadParkingSlots(String parkingName, int totalSlots) {
        gridParkingSlots.removeAllViews();
        List<TextView> slotViews = new ArrayList<>();

        int totalColumns = 4;
        gridParkingSlots.setColumnCount(totalColumns);

        int paddingDp = 8;
        int paddingPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, paddingDp, getResources().getDisplayMetrics());

        int parentWidth = gridParkingSlots.getWidth() - gridParkingSlots.getPaddingLeft() - gridParkingSlots.getPaddingRight();
        int boxSize = (parentWidth - (paddingPx * (totalColumns + 1))) / totalColumns;
        if (boxSize <= 0) boxSize = 120;

        for (int i = 1; i <= totalSlots; i++) {
            TextView slot = new TextView(getContext());
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = boxSize;
            params.height = boxSize;
            params.setMargins(paddingPx * 2, paddingPx, paddingPx, paddingPx);
            slot.setLayoutParams(params);
            slot.setBackgroundColor(Color.GREEN); // default free
            slot.setGravity(Gravity.CENTER);
            slot.setText(String.valueOf(i));
            slot.setTextColor(Color.WHITE);
            slot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            slotViews.add(slot);
            gridParkingSlots.addView(slot);
        }

        // Load bookings
        dbRefBookings.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int bookedCount = 0;

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    for (DataSnapshot bookingSnap : userSnap.getChildren()) {
                        String bookedParking = bookingSnap.child("parkingAddress").getValue(String.class);
                        String dateTime = bookingSnap.child("dateTime").getValue(String.class);
                        String remark = bookingSnap.child("remark").getValue(String.class); // new

                        int duration = 0;
                        Object durObj = bookingSnap.child("duration").getValue();
                        if (durObj instanceof Long) duration = ((Long) durObj).intValue();
                        else if (durObj instanceof String) duration = Integer.parseInt((String) durObj);

                        if (bookedParking == null || dateTime == null || duration <= 0) continue;
                        if (!bookedParking.contains(parkingName)) continue;

                        try {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                            Date bookingStart = sdf.parse(dateTime);
                            Date bookingEnd = new Date(bookingStart.getTime() + duration*60*60*1000);
                            Date now = new Date();

                            if ("Exit".equalsIgnoreCase(remark)) {
                                // Booking marked as exited, leave slot free
                                continue;
                            }

                            if (now.after(bookingStart) && now.before(bookingEnd)) {
                                if (bookedCount < slotViews.size()) {
                                    slotViews.get(bookedCount).setBackgroundColor(Color.RED);
                                    bookedCount++;
                                }
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }


}
