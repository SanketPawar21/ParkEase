package com.idealtech.parkease.Fragment;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.Activities.LoginActivity;
import com.idealtech.parkease.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class A_ProfileFragment extends Fragment {

    private static final String TAG = "A_ProfileFragment";
    private static final int MAX_IMAGE_SIZE = 1024;

    private ShapeableImageView profileImageView;
    private FloatingActionButton editPhotoButton;
    private TextInputEditText nameEditText, phoneEditText, roleEditText;
    private TextInputEditText currentPasswordEditText, newPasswordEditText, confirmPasswordEditText;
    private View saveProfileButton, changePasswordButton, logoutButton;

    private DatabaseReference usersDatabaseReference;
    private FirebaseUser firebaseUser;

    private String currentUserUid;
    private Map<String, Object> currentUserData;

    private ActivityResultLauncher<String> permissionLauncher;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        usersDatabaseReference = FirebaseDatabase.getInstance().getReference("Users");
        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            currentUserUid = firebaseUser.getUid();
        } else {
            Toast.makeText(getContext(), "User not logged in. Please login again.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(requireActivity(), LoginActivity.class));
            requireActivity().finish();
        }

        initializeActivityResultLaunchers();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_a__profile, container, false);

        initializeViews(view);
        setupClickListeners();
        loadUserData();

        return view;
    }

    private void initializeViews(View view) {
        profileImageView = view.findViewById(R.id.profileImageView);
        editPhotoButton = view.findViewById(R.id.editPhotoButton);
        nameEditText = view.findViewById(R.id.nameEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        roleEditText = view.findViewById(R.id.roleEditText);
        currentPasswordEditText = view.findViewById(R.id.currentPasswordEditText);
        newPasswordEditText = view.findViewById(R.id.newPasswordEditText);
        confirmPasswordEditText = view.findViewById(R.id.confirmPasswordEditText);
        saveProfileButton = view.findViewById(R.id.saveProfileButton);
        changePasswordButton = view.findViewById(R.id.changePasswordButton);
        logoutButton = view.findViewById(R.id.logoutButton);
    }

    private void setupClickListeners() {
        editPhotoButton.setOnClickListener(v -> checkPermissionAndPickImage());
        profileImageView.setOnClickListener(v -> checkPermissionAndPickImage());
        saveProfileButton.setOnClickListener(v -> saveProfile());
        changePasswordButton.setOnClickListener(v -> changePassword());
        logoutButton.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void initializeActivityResultLaunchers() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openImagePicker();
                    } else {
                        Toast.makeText(getContext(), "Permission denied. Cannot access photos.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == requireActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            processAndSaveProfilePhoto(imageUri);
                        }
                    }
                }
        );
    }

    private void loadUserData() {
        if (currentUserUid == null) return;

        usersDatabaseReference.child(currentUserUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentUserData = (Map<String, Object>) snapshot.getValue();
                    populateFields();
                } else {
                    Toast.makeText(getContext(), "User data not found. Please login again.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading user data: " + error.getMessage());
            }
        });
    }

    private void populateFields() {
        if (currentUserData == null) return;

        nameEditText.setText((String) currentUserData.get("name"));
        phoneEditText.setText((String) currentUserData.get("phone"));
        roleEditText.setText((String) currentUserData.get("role"));

        String profilePhotoUrl = (String) currentUserData.get("profilePhotoUrl");
        if (profilePhotoUrl != null && !profilePhotoUrl.isEmpty()) {
            loadProfilePhotoFromBase64(profilePhotoUrl);
        }
    }

    private void loadProfilePhotoFromBase64(String base64String) {
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            if (bitmap != null) {
                profileImageView.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading profile photo: " + e.getMessage());
            profileImageView.setImageResource(R.drawable.ic_profile);
        }
    }

    private void checkPermissionAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            } else {
                openImagePicker();
            }
        } else {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            } else {
                openImagePicker();
            }
        }
    }

    private void openImagePicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening image picker: " + e.getMessage());
        }
    }

    private void processAndSaveProfilePhoto(Uri imageUri) {
        try {
            Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
            Bitmap compressedBitmap = compressAndResizeImage(originalBitmap);
            String base64String = bitmapToBase64(compressedBitmap);
            updateProfileInDatabase("profilePhotoUrl", base64String);
        } catch (IOException e) {
            Log.e(TAG, "Error processing image: " + e.getMessage());
        }
    }

    private Bitmap compressAndResizeImage(Bitmap originalBitmap) {
        int originalWidth = originalBitmap.getWidth();
        int originalHeight = originalBitmap.getHeight();
        float scale = Math.min((float) MAX_IMAGE_SIZE / originalWidth, (float) MAX_IMAGE_SIZE / originalHeight);
        int newWidth = Math.round(originalWidth * scale);
        int newHeight = Math.round(originalHeight * scale);
        return Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
    }

    private void updateProfileInDatabase(String key, Object value) {
        if (currentUserUid == null) return;

        Map<String, Object> updates = new HashMap<>();
        updates.put(key, value);

        usersDatabaseReference.child(currentUserUid).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    if (currentUserData != null) currentUserData.put(key, value);
                    if (key.equals("profilePhotoUrl")) loadProfilePhotoFromBase64((String) value);
                    Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error updating profile: " + e.getMessage()));
    }

    private void saveProfile() {
        String name = nameEditText.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(getContext(), "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }
        updateProfileInDatabase("name", name);
    }

    private void changePassword() {
        if (currentUserData == null) return;

        String currentPassword = currentPasswordEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all password fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        String storedPassword = (String) currentUserData.get("password");
        if (storedPassword == null || !storedPassword.equals(currentPassword)) {
            Toast.makeText(getContext(), "Current password incorrect", Toast.LENGTH_SHORT).show();
            return;
        }

        updateProfileInDatabase("password", newPassword);
        currentPasswordEditText.setText("");
        newPasswordEditText.setText("");
        confirmPasswordEditText.setText("");
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", 0);
        prefs.edit().clear().apply();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
