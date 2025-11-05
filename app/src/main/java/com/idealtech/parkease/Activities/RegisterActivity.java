package com.idealtech.parkease.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.idealtech.parkease.R;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText nameEditText, phoneEditText, emailEditText, passwordEditText, cPasswordEditText;
    private MaterialButton registerButton;
    private TextView loginText;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_activity); // your XML file

        // Firebase Init
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // UI Init
        nameEditText = findViewById(R.id.NameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        cPasswordEditText = findViewById(R.id.c_passwordEditText);
        registerButton = findViewById(R.id.loginButton);
        loginText = findViewById(R.id.loginText);

        // Register Button Click
        registerButton.setOnClickListener(v -> registerUser());

        // Go to Login
        loginText.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String cPassword = cPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Enter name");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            phoneEditText.setError("Enter phone");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Enter email");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(cPassword)) {
            cPasswordEditText.setError("Passwords do not match");
            return;
        }

        // Create user in FirebaseAuth
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser firebaseUser = mAuth.getCurrentUser();
                if (firebaseUser != null) {
                    String uid = firebaseUser.getUid();

                    // Save user details in Realtime Database
                    HashMap<String, Object> userMap = new HashMap<>();
                    userMap.put("uid", uid);
                    userMap.put("name", name);
                    userMap.put("phone", phone);
                    userMap.put("email", email);
                    userMap.put("role", "User"); // default role user

                    usersRef.child(uid).setValue(userMap).addOnCompleteListener(dbTask -> {
                        if (dbTask.isSuccessful()) {
                            Toast.makeText(RegisterActivity.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterActivity.this, UserDashboardActivity.class));
                            finish();
                        } else {
                            Toast.makeText(RegisterActivity.this, "Failed to save user data", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } else {
                Toast.makeText(RegisterActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
