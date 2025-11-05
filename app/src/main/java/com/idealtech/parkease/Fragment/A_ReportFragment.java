package com.idealtech.parkease.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.Adapter.R_BookingAdapter;
import com.idealtech.parkease.Model.BookingModel;
import com.idealtech.parkease.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class A_ReportFragment extends Fragment {

    private BarChart barChartRevenue;
    private Spinner spinnerDateRange, spinnerArea;
    private RecyclerView R_view;

    private DatabaseReference dbRef;
    private ArrayList<BookingModel> bookingList = new ArrayList<>();
    private R_BookingAdapter bookingAdapter;

    private int totalRevenue = 0, totalBookings = 0, totalUsers = 0;
    private boolean areaLoaded = false, bookingsLoaded = false;

    public A_ReportFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_a__report, container, false);

        barChartRevenue = view.findViewById(R.id.barChartRevenue);
        spinnerDateRange = view.findViewById(R.id.spinnerDateRange);
        spinnerArea = view.findViewById(R.id.spinnerArea);
        R_view = view.findViewById(R.id.R_view);

        dbRef = FirebaseDatabase.getInstance().getReference();

        R_view.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingAdapter = new R_BookingAdapter(bookingList);
        R_view.setAdapter(bookingAdapter);

        setupSpinners();
        loadUsers();
        loadBookings();
        loadParkingAreas();

        return view;
    }

    private void setupSpinners() {
        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Day", "Week", "Month"});
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDateRange.setAdapter(dateAdapter);

        spinnerDateRange.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterBookings();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterBookings();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadUsers() {
        dbRef.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                totalUsers = (int) snapshot.getChildrenCount();
                updateBarChart();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadBookings() {
        dbRef.child("Bookings").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();
                totalRevenue = 0;
                totalBookings = 0;

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    for (DataSnapshot bookingSnap : userSnap.getChildren()) {
                        BookingModel booking = bookingSnap.getValue(BookingModel.class);
                        if (booking != null) {
                            bookingList.add(booking);
                            totalBookings++;
                            totalRevenue += booking.getAmount();
                        }
                    }
                }

                bookingsLoaded = true;
                updateBarChart();
                filterBookings();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadParkingAreas() {
        dbRef.child("ParkingAreas").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<String> areas = new ArrayList<>();
                areas.add("All Areas");
                for (DataSnapshot snap : snapshot.getChildren()) {
                    String name = snap.child("name").getValue(String.class);
                    if (name != null && !areas.contains(name)) areas.add(name);
                }

                if (!isAdded()) return; // prevent crash if fragment detached
                ArrayAdapter<String> areaAdapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item, areas);
                areaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerArea.setAdapter(areaAdapter);

                areaLoaded = true;
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateBarChart() {
        // ✅ Fix: prevent crash if fragment not attached
        if (!isAdded() || getContext() == null) return;

        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, totalRevenue));
        entries.add(new BarEntry(1, totalBookings));
        entries.add(new BarEntry(2, totalUsers));

        BarDataSet dataSet = new BarDataSet(entries, "Report Summary");

        // ✅ Safe color fetching
        int purple700 = requireContext().getColor(R.color.purple_700);
        int teal200 = requireContext().getColor(R.color.teal_200);
        int purple200 = requireContext().getColor(R.color.purple_200);

        dataSet.setColors(new int[]{purple700, teal200, purple200});

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);
        barChartRevenue.setData(data);
        barChartRevenue.getDescription().setEnabled(false);
        barChartRevenue.invalidate();
    }

    private void filterBookings() {
        if (!bookingsLoaded || !areaLoaded ||
                spinnerDateRange.getSelectedItem() == null ||
                spinnerArea.getSelectedItem() == null) {
            return;
        }

        String dateFilter = spinnerDateRange.getSelectedItem().toString();
        String areaFilter = spinnerArea.getSelectedItem().toString();

        ArrayList<BookingModel> filtered = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Calendar now = Calendar.getInstance();

        for (BookingModel booking : bookingList) {
            boolean match = true;

            try {
                Date bookingDate = sdf.parse(booking.getDateTime());
                if (bookingDate != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(bookingDate);

                    if (dateFilter.equals("Day")) {
                        match = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
                    } else if (dateFilter.equals("Week")) {
                        match = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                cal.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR);
                    } else if (dateFilter.equals("Month")) {
                        match = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                cal.get(Calendar.MONTH) == now.get(Calendar.MONTH);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            if (!areaFilter.equals("All Areas")) {
                String parkingAddress = booking.getParkingAddress();
                if (parkingAddress == null ||
                        !parkingAddress.trim().toLowerCase().contains(areaFilter.trim().toLowerCase())) {
                    match = false;
                }
            }

            if (match) filtered.add(booking);
        }

        bookingAdapter.updateData(filtered);
    }
}
