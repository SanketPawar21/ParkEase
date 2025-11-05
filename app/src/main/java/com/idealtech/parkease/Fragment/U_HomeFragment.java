package com.idealtech.parkease.Fragment;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class U_HomeFragment extends Fragment {

    private TextInputEditText etCity, etBookingDuration;
    private Spinner spinnerVehicle, spinnerParkingArea;
    private TextView tvTotalAmount, tvDateTime;
    private Button btnBookSlot;
    private FloatingActionButton fabAddBooking;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;

    private ArrayList<String> vehicleList = new ArrayList<>();
    private ArrayAdapter<String> vehicleAdapter;

    private ArrayList<String> parkingList = new ArrayList<>();
    private ArrayAdapter<String> parkingAdapter;

    private int selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute;

    public U_HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_u__home, container, false);

        etCity = view.findViewById(R.id.etCity);
        etBookingDuration = view.findViewById(R.id.etBookingDuration);
        spinnerVehicle = view.findViewById(R.id.spinnerVehicle);
        spinnerParkingArea = view.findViewById(R.id.spinnerParkingArea);
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount);
        tvDateTime = view.findViewById(R.id.tvDateTime);
        btnBookSlot = view.findViewById(R.id.btnBookSlot);
        fabAddBooking = view.findViewById(R.id.fabAddBooking);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference();

        // Vehicle spinner
        vehicleAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, vehicleList);
        vehicleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicle.setAdapter(vehicleAdapter);
        loadVehicles();

        // Parking area spinner
        parkingAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, parkingList);
        parkingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerParkingArea.setAdapter(parkingAdapter);
        loadParkingAreas();

        fabAddBooking.setOnClickListener(v -> openAddVehicleDialog());

        // Now show payment dialog first
        btnBookSlot.setOnClickListener(v -> openPaymentDialog());

        tvDateTime.setOnClickListener(v -> showDateTimePicker());

        // Listen to duration input changes
        etBookingDuration.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateAmount(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Set current date & time initially
        Calendar calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
        selectedHour = calendar.get(Calendar.HOUR_OF_DAY);
        selectedMinute = calendar.get(Calendar.MINUTE);
        updateDateTimeText();

        return view;
    }

    private void updateDateTimeText() {
        tvDateTime.setText(String.format("%02d/%02d/%04d %02d:%02d",
                selectedDay, selectedMonth + 1, selectedYear, selectedHour, selectedMinute));
    }

    private void showDateTimePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedYear = year;
                    selectedMonth = month;
                    selectedDay = dayOfMonth;

                    TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(),
                            (timeView, hourOfDay, minute) -> {
                                selectedHour = hourOfDay;
                                selectedMinute = minute;
                                updateDateTimeText();
                            }, selectedHour, selectedMinute, false);

                    timePickerDialog.show();
                }, selectedYear, selectedMonth, selectedDay);

        datePickerDialog.show();
    }

    private void loadVehicles() {
        String uid = mAuth.getCurrentUser().getUid();
        dbRef.child("Vehicles").child(uid).addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                vehicleList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String vehicleName = ds.child("vehicleName").getValue(String.class);
                    String vehicleType = ds.child("vehicleType").getValue(String.class);
                    String vehicleNumber = ds.child("vehicleNumber").getValue(String.class);

                    if (vehicleName != null && vehicleType != null) {
                        vehicleList.add(vehicleType + " - " + vehicleName + " (" + vehicleNumber + ")");
                    }
                }
                vehicleAdapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Failed to load vehicles", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadParkingAreas() {
        dbRef.child("ParkingAreas").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                parkingList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String name = ds.child("name").getValue(String.class);
                    String address = ds.child("address").getValue(String.class);
                    if (name != null && address != null) {
                        parkingList.add(name + " - " + address);
                    }
                }
                parkingAdapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Failed to load parking areas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openAddVehicleDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_vehicle, null);
        builder.setView(dialogView);

        Spinner spinnerVehicleType = dialogView.findViewById(R.id.spinnerVehicleType);
        EditText etVehicleName = dialogView.findViewById(R.id.etVehicleName);
        EditText etVehicleNumber = dialogView.findViewById(R.id.etVehicleNumber);
        Button btnSaveVehicle = dialogView.findViewById(R.id.btnSaveVehicle);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Car", "Bike", "Other"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicleType.setAdapter(typeAdapter);

        AlertDialog dialog = builder.create();
        btnSaveVehicle.setOnClickListener(v -> {
            String type = spinnerVehicleType.getSelectedItem().toString();
            String name = etVehicleName.getText().toString().trim();
            String number = etVehicleNumber.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(number)) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String uid = mAuth.getCurrentUser().getUid();
            String vehicleId = dbRef.child("Vehicles").child(uid).push().getKey();

            HashMap<String, Object> map = new HashMap<>();
            map.put("vehicleType", type);
            map.put("vehicleName", name);
            map.put("vehicleNumber", number);

            dbRef.child("Vehicles").child(uid).child(vehicleId).setValue(map)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(requireContext(), "Vehicle added", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        dialog.show();
    }

    private void updateAmount() {
        String durationStr = etBookingDuration.getText().toString().trim();
        String selectedVehicle = (String) spinnerVehicle.getSelectedItem();

        if (TextUtils.isEmpty(durationStr) || selectedVehicle == null) {
            tvTotalAmount.setText("Total Amount: ₹0");
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            tvTotalAmount.setText("Total Amount: ₹0");
            return;
        }

        int amount = selectedVehicle.toLowerCase().contains("car") ? duration * 100 : duration * 50;
        tvTotalAmount.setText("Total Amount: ₹" + amount);
    }

    private void openPaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_payment, null);
        builder.setView(dialogView);

        Spinner spinnerPaymentMethod = dialogView.findViewById(R.id.spinnerPaymentMethod);
        View layoutCard = dialogView.findViewById(R.id.layoutCard);
        View layoutUPI = dialogView.findViewById(R.id.layoutUPI);
        EditText etCardNumber = dialogView.findViewById(R.id.etCardNumber);
        EditText etExpiry = dialogView.findViewById(R.id.etExpiry);
        EditText etCVV = dialogView.findViewById(R.id.etCVV);
        Button btnConfirmPayment = dialogView.findViewById(R.id.btnConfirmPayment);

        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Card", "UPI"});
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentMethod.setAdapter(paymentAdapter);

        spinnerPaymentMethod.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String method = (String) parent.getItemAtPosition(position);
                layoutCard.setVisibility(method.equals("Card") ? View.VISIBLE : View.GONE);
                layoutUPI.setVisibility(method.equals("UPI") ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        AlertDialog dialog = builder.create();

        btnConfirmPayment.setOnClickListener(v -> {
            String method = (String) spinnerPaymentMethod.getSelectedItem();

            if (method.equals("Card")) {
                String card = etCardNumber.getText().toString().trim();
                String expiry = etExpiry.getText().toString().trim();
                String cvv = etCVV.getText().toString().trim();

                if (TextUtils.isEmpty(card) || TextUtils.isEmpty(expiry) || TextUtils.isEmpty(cvv)) {
                    Toast.makeText(requireContext(), "Enter card details", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else if (method.equals("UPI")) {
                Toast.makeText(requireContext(), "UPI Payment Initiated", Toast.LENGTH_SHORT).show();
            }

            bookParkingSlot(method);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void bookParkingSlot(String paymentMethod) {
        String city = etCity.getText().toString().trim();
        String address = (String) spinnerParkingArea.getSelectedItem();
        String durationStr = etBookingDuration.getText().toString().trim();
        String selectedVehicle = (String) spinnerVehicle.getSelectedItem();

        if (TextUtils.isEmpty(city) || TextUtils.isEmpty(address) || TextUtils.isEmpty(durationStr) || selectedVehicle == null) {
            Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int duration = Integer.parseInt(durationStr);
        int amount = selectedVehicle.toLowerCase().contains("car") ? duration * 100 : duration * 50;
        tvTotalAmount.setText("Total Amount: ₹" + amount);

        String dateTime = String.format("%02d/%02d/%04d %02d:%02d",
                selectedDay, selectedMonth + 1, selectedYear, selectedHour, selectedMinute);

        String uid = mAuth.getCurrentUser().getUid();

        // ✅ Fetch user info and check fragment attached
        dbRef.child("Users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return; // Skip if fragment detached

                String userName = snapshot.child("name").getValue(String.class);
                String userMobile = snapshot.child("phone").getValue(String.class);

                String bookingId = dbRef.child("Bookings").child(uid).push().getKey();

                HashMap<String, Object> map = new HashMap<>();
                map.put("city", city);
                map.put("parkingAddress", address);
                map.put("vehicle", selectedVehicle);
                map.put("duration", duration);
                map.put("amount", amount);
                map.put("dateTime", dateTime);
                map.put("paymentStatus", "Paid (" + paymentMethod + ")");
                map.put("userName", userName != null ? userName : "N/A");
                map.put("userMobile", userMobile != null ? userMobile : "N/A");

                dbRef.child("Bookings").child(uid).child(bookingId).setValue(map)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(requireContext(), "Booking Confirmed & Payment Successful", Toast.LENGTH_SHORT).show();
                            clearForm();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to fetch user info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearForm() {
        etCity.setText("");
        etBookingDuration.setText("");
        tvTotalAmount.setText("Total Amount: ₹0");
        spinnerVehicle.setSelection(0);
        spinnerParkingArea.setSelection(0);

        Calendar calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
        selectedHour = calendar.get(Calendar.HOUR_OF_DAY);
        selectedMinute = calendar.get(Calendar.MINUTE);
        updateDateTimeText();
    }
}
