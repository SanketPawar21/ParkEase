package com.idealtech.parkease.Activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.idealtech.parkease.Fragment.A_HomeFragment;
import com.idealtech.parkease.Fragment.A_MapFragment;
import com.idealtech.parkease.Fragment.A_ParkingAFragment;
import com.idealtech.parkease.Fragment.A_ParkingFragment;
import com.idealtech.parkease.Fragment.A_ProfileFragment;
import com.idealtech.parkease.Fragment.A_ReportFragment;
import com.idealtech.parkease.Fragment.A_UsersFragment;
import com.idealtech.parkease.Fragment.BookingListFragment;
import com.idealtech.parkease.Fragment.ParkingSlotsFragment;
import com.idealtech.parkease.R;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private Fragment currentFragment;

    private TextView nameTextView, emailTextView, roleTextView;
    private ShapeableImageView profileImageView;

    private DatabaseReference dbRef;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admindashboard_activity);

        // Executor for background image loading
        executorService = Executors.newSingleThreadExecutor();

        // Status bar color
        Window window = this.getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.lcolor));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Drawer header setup
        View headerView = navigationView.getHeaderView(0);
        profileImageView = headerView.findViewById(R.id.imageProfile);
        nameTextView = headerView.findViewById(R.id.textName);
        emailTextView = headerView.findViewById(R.id.textphone);
        roleTextView = headerView.findViewById(R.id.textRole);
        roleTextView.setText("Administrator");

        // Load admin info
        loadAdminInfo();

        // Drawer toggle setup
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Default fragment
        if (savedInstanceState == null) {
            loadFragment(new A_HomeFragment());
            bottomNavigationView.setSelectedItemId(R.id.home);
        }

        // Bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.home) {
                selected = new A_HomeFragment();
            } else if (id == R.id.Parking) {
                selected = new A_ParkingFragment();
            } else if (id == R.id.report) {
                selected = new A_ReportFragment();
            }
            if (selected != null) {
                loadFragment(selected);
                return true;
            }
            return false;
        });

        // Navigation Drawer menu
        navigationView.setNavigationItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();

            if (id == R.id.nav_profile) {
                selected = new A_ProfileFragment();
            } else if (id == R.id.nav_User) {
                selected = new A_UsersFragment();
            } else if (id == R.id.nav_Map) {
                selected = new A_MapFragment();
            } else if (id == R.id.nav_List) {
                selected = new A_ParkingAFragment();
            } else if (id == R.id.nav_slots) {
                selected = new ParkingSlotsFragment();
            } else if (id == R.id.nav_Booking) {
                selected = new BookingListFragment();
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                finish();
                return true;
            }

            if (selected != null) {
                loadFragment(selected);
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null && (currentFragment == null || !currentFragment.getClass().equals(fragment.getClass()))) {
            currentFragment = fragment;
            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
                    .replace(R.id.adminFragmentContainer, fragment)
                    .commitAllowingStateLoss();
        }
    }

    private void loadAdminInfo() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        dbRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class);
                    String imageBase64 = snapshot.child("profilePhotoUrl").getValue(String.class);

                    if (name != null) nameTextView.setText(name);
                    if (phone != null) emailTextView.setText(phone);
                    if (role != null) roleTextView.setText(role);

                    if (imageBase64 != null && !imageBase64.isEmpty()) {
                        executorService.execute(() -> {
                            try {
                                byte[] decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT);
                                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                                runOnUiThread(() -> {
                                    if (bitmap != null) {
                                        profileImageView.setImageBitmap(bitmap);
                                        profileImageView.setClipToOutline(true);
                                    }
                                });
                            } catch (Exception e) {
                                runOnUiThread(() ->
                                        Toast.makeText(AdminDashboardActivity.this, "Image load error", Toast.LENGTH_SHORT).show()
                                );
                            }
                        });
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AdminDashboardActivity.this, "Failed to load admin info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
