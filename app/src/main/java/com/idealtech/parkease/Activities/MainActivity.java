package com.idealtech.parkease.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.R;

public class MainActivity extends AppCompatActivity {

    private VideoView logoVideo;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logoVideo = findViewById(R.id.Logo_v);

        // Play video from raw folder
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.logo_v); // Put your video in res/raw/logo_video.mp4
        logoVideo.setVideoURI(videoUri);
        logoVideo.start();

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // Listener for video end
        logoVideo.setOnCompletionListener(mp -> checkUserRole());
    }

    private void checkUserRole() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            // Check role in Firebase Realtime Database
            usersRef.child(user.getUid()).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String role = snapshot.getValue(String.class);
                    if (role != null) {
                        if (role.equals("user")) {
                            startActivity(new Intent(MainActivity.this, UserDashboardActivity.class));
                        } else if (role.equals("Admin")) {
                            startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                        } else {
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        }
                    } else {
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    }
                    finish();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                }
            });
        } else {
            // No user logged in
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }
}
