package com.example.cleaner_dashboard;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CleanerHomeActivity extends AppCompatActivity {

    private static final String TAG = "CleanerHomeActivity";
    RecyclerView rvAssignments;
    AssignmentAdapter adapter;
    List<Assignment> list = new ArrayList<>();

    String cleanerId;
    String cleanerName;
    String cleanerPhone;
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cleaner_home);

        Log.d(TAG, "CleanerHomeActivity created");

        try {
            // Get cleaner details from login
            cleanerId = getIntent().getStringExtra("cleanerId");
            cleanerName = getIntent().getStringExtra("cleanerName");
            cleanerPhone = getIntent().getStringExtra("cleanerPhone");

            Log.d(TAG, "Received cleanerId: " + cleanerId);
            Log.d(TAG, "Received cleanerName: " + cleanerName);

            if (cleanerId == null || cleanerId.isEmpty()) {
                Log.e(TAG, "Cleaner ID is null or empty");
                Toast.makeText(this, "Error: Cleaner ID not found. Please login again.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            rvAssignments = findViewById(R.id.rvAssignments);
            rvAssignments.setLayoutManager(new LinearLayoutManager(this));

            ref = FirebaseDatabase.getInstance(
                    "https://miniproject-1fe84-default-rtdb.firebaseio.com/"
            ).getReference("cleaner_assignments").child(cleanerId);

            Log.d(TAG, "Firebase path: cleaner_assignments/" + cleanerId);

            loadAssignments();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadAssignments() {
        Log.d(TAG, "Loading assignments for cleaner: " + cleanerId);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot ds) {
                try {
                    Log.d(TAG, "DataSnapshot received: " + ds.getChildrenCount() + " items");

                    list.clear();
                    for (DataSnapshot snap : ds.getChildren()) {
                        Log.d(TAG, "Processing assignment: " + snap.getKey());

                        Assignment a = snap.getValue(Assignment.class);
                        if (a != null) {
                            a.setBookingId(snap.getKey()); // Set the booking ID
                            list.add(a);
                            Log.d(TAG, "Added assignment: " + a.toString());
                        } else {
                            Log.e(TAG, "Assignment is null for snapshot: " + snap.getKey());
                        }
                    }

                    Log.d(TAG, "Total assignments loaded: " + list.size());

                    if (list.isEmpty()) {
                        Toast.makeText(CleanerHomeActivity.this, "No assignments found", Toast.LENGTH_SHORT).show();
                    }

                    // In CleanerHomeActivity.java, update this line:
                    if (adapter == null) {
                        adapter = new AssignmentAdapter(CleanerHomeActivity.this, list, cleanerId, cleanerName, cleanerPhone);
                        rvAssignments.setAdapter(adapter);
                    } else {
                        adapter.updateList(list);
                    }

                } catch (Exception e) {
                    Log.e(TAG, "Error in onDataChange: " + e.getMessage(), e);
                    Toast.makeText(CleanerHomeActivity.this, "Error loading assignments", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Database error: " + error.getMessage());
                Toast.makeText(CleanerHomeActivity.this, "Failed to load assignments: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}