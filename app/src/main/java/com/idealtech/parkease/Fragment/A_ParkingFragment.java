package com.idealtech.parkease.Fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.idealtech.parkease.R;

import java.util.HashMap;
import java.util.UUID;

public class A_ParkingFragment extends Fragment {

    private TextInputEditText etParkingName, etParkingAddress, etParkingSlots, etBikeCharges, etCarCharges;
    private MaterialButton btnSaveParking;
    private DatabaseReference databaseReference;

    public A_ParkingFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_a__parking, container, false);

        // Initialize Views
        etParkingName = view.findViewById(R.id.etParkingName);
        etParkingAddress = view.findViewById(R.id.etParkingAddress);
        etParkingSlots = view.findViewById(R.id.etParkingSlots);
        etBikeCharges = view.findViewById(R.id.etBikeCharges);
        etCarCharges = view.findViewById(R.id.etCarCharges);
        btnSaveParking = view.findViewById(R.id.btnSaveParking);

        // Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("ParkingAreas");

        // Save button click
        btnSaveParking.setOnClickListener(v -> saveParkingArea());

        return view;
    }

    private void saveParkingArea() {
        String name = etParkingName.getText().toString().trim();
        String address = etParkingAddress.getText().toString().trim();
        String slots = etParkingSlots.getText().toString().trim();
        String bikeCharges = etBikeCharges.getText().toString().trim();
        String carCharges = etCarCharges.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(address) ||
                TextUtils.isEmpty(slots) || TextUtils.isEmpty(bikeCharges) || TextUtils.isEmpty(carCharges)) {
            Toast.makeText(getActivity(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Unique ID for parking area
        String parkingId = UUID.randomUUID().toString();

        // Data map
        HashMap<String, Object> parkingData = new HashMap<>();
        parkingData.put("parkingId", parkingId);
        parkingData.put("name", name);
        parkingData.put("address", address);
        parkingData.put("slots", Integer.parseInt(slots));
        parkingData.put("bikeCharges", Integer.parseInt(bikeCharges));
        parkingData.put("carCharges", Integer.parseInt(carCharges));

        // Store in Firebase
        databaseReference.child(parkingId).setValue(parkingData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getActivity(), "Parking Area Saved", Toast.LENGTH_SHORT).show();
                    clearFields();
                })
                .addOnFailureListener(e -> Toast.makeText(getActivity(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void clearFields() {
        etParkingName.setText("");
        etParkingAddress.setText("");
        etParkingSlots.setText("");
        etBikeCharges.setText("");
        etCarCharges.setText("");
    }
}
