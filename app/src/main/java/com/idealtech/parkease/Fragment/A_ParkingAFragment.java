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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.Adapter.ParkingAreaAdapter;
import com.idealtech.parkease.Model.ParkingArea;
import com.idealtech.parkease.R;

import java.util.ArrayList;
import java.util.Locale;

public class A_ParkingAFragment extends Fragment {

    private RecyclerView recyclerParkingAreas;
    private ParkingAreaAdapter adapter;
    private ArrayList<ParkingArea> parkingList = new ArrayList<>();
    private ArrayList<ParkingArea> filteredList = new ArrayList<>();
    private DatabaseReference dbRef;
    private SearchView searchView;

    public A_ParkingAFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_a__parking_a, container, false);

        recyclerParkingAreas = view.findViewById(R.id.recyclerParkingAreas);
        searchView = view.findViewById(R.id.searchParking);

        recyclerParkingAreas.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ParkingAreaAdapter(requireContext(), filteredList);
        recyclerParkingAreas.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("ParkingAreas");

        loadParkingAreas();
        setupSearch();

        return view;
    }

    private void loadParkingAreas() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                parkingList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ParkingArea area = ds.getValue(ParkingArea.class);
                    if (area != null) {
                        area.setParkingId(ds.getKey()); // ✅ Store Firebase key for deletion
                        parkingList.add(area);
                    }
                }

                filteredList.clear();
                filteredList.addAll(parkingList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Optional: log or toast error
            }
        });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterList(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return true;
            }
        });
    }

    private void filterList(String text) {
        filteredList.clear();

        if (text == null || text.trim().isEmpty()) {
            filteredList.addAll(parkingList);
        } else {
            String query = text.toLowerCase(Locale.getDefault());
            for (ParkingArea area : parkingList) {
                if ((area.getName() != null && area.getName().toLowerCase().contains(query)) ||
                        (area.getAddress() != null && area.getAddress().toLowerCase().contains(query))) {
                    filteredList.add(area);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }
}
