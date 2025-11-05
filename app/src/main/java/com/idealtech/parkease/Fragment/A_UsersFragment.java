package com.idealtech.parkease.Fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.idealtech.parkease.Model.User;
import com.idealtech.parkease.R;

import java.util.ArrayList;

public class A_UsersFragment extends Fragment {

    private ListView listViewUsers;
    private SearchView searchViewUsers;

    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private DatabaseReference dbRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_a__users, container, false);

        listViewUsers = view.findViewById(R.id.listViewUsers);
        searchViewUsers = view.findViewById(R.id.searchViewUsers);

        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, displayList);
        listViewUsers.setAdapter(adapter);

        loadUsers();

        searchViewUsers.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterUsers(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });

        return view;
    }

    private void loadUsers() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                displayList.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String name = ds.child("name").getValue(String.class);
                    String email = ds.child("email").getValue(String.class);
                    String phone = ds.child("phone").getValue(String.class);

                    if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(email)) {
                        User user = new User(name, email, phone);
                        userList.add(user);
                        displayList.add(formatUser(user));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filterUsers(String query) {
        displayList.clear();
        query = query.toLowerCase();

        for (User user : userList) {
            if ((user.name != null && user.name.toLowerCase().contains(query)) ||
                    (user.email != null && user.email.toLowerCase().contains(query)) ||
                    (user.phone != null && user.phone.contains(query))) {

                displayList.add(formatUser(user));
            }
        }

        adapter.notifyDataSetChanged();
    }

    private String formatUser(User user) {
        return "Name: " + user.name + "\nEmail: " + user.email + "\nPhone: " + user.phone;
    }
}
