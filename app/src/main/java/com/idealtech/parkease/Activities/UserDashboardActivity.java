package com.idealtech.parkease.Activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.idealtech.parkease.Fragment.ParkingSlotsFragment;
import com.idealtech.parkease.R;
import com.idealtech.parkease.Fragment.U_HistoryFragment;
import com.idealtech.parkease.Fragment.U_HomeFragment;
import com.idealtech.parkease.Fragment.U_MapFragment;
import com.idealtech.parkease.Fragment.U_ProfileFragment;

public class UserDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Set status bar and navigation bar color to sky blue
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#039BE5"));
        window.setNavigationBarColor(Color.parseColor("#039BE5"));


        setContentView(R.layout.userdashboard_activity);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Apply padding for status bar height to avoid text cutting
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    statusBarInsets.top,
                    v.getPaddingRight(),
                    v.getPaddingBottom()
            );
            return insets;
        });

        // Apply padding for bottom nav to avoid overlap
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigationView, (v, insets) -> {
            Insets navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    navBarInsets.bottom
            );
            return insets;
        });

        // Load default fragment
        replaceFragment(new U_HomeFragment());

        // Handle navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment;
            int itemId = item.getItemId();

            if (itemId == R.id.home) {
                selectedFragment = new U_HomeFragment();
            } else if (itemId == R.id.profile) {
                selectedFragment = new U_ProfileFragment();
            } else if (itemId == R.id.Parking) {
                selectedFragment = new U_HistoryFragment();
            } else if (itemId == R.id.nav_slots) {
                selectedFragment = new ParkingSlotsFragment();
            } else if (itemId == R.id.u_Map) {
                selectedFragment = new U_MapFragment();
            } else {
                return false;
            }

            replaceFragment(selectedFragment);
            return true;
        });
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.adminFragmentContainer, fragment);
        transaction.commit();
    }
}
