package com.example.cleaner_dashboard;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmailLogin, etPasswordLogin;
    private Button btnLogin;
    private TextView tvSignupLink;
    private DatabaseReference cleanersRef;
    private ProgressDialog progressDialog;
    private static final String DB_URL = "https://miniproject-1fe84-default-rtdb.firebaseio.com/";

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Log.d(TAG, "LoginActivity created");

        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignupLink = findViewById(R.id.tvSignupLink);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in...");

        cleanersRef = FirebaseDatabase.getInstance(DB_URL).getReference("cleaners");

        Log.d(TAG, "Firebase reference initialized");

        btnLogin.setOnClickListener(v -> attemptLogin());
//        tvSignupLink.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmailLogin.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = etPasswordLogin.getText().toString();

        Log.d(TAG, "Attempting login for email: " + email);
        Log.d(TAG, "Password entered: " + password);

        if (TextUtils.isEmpty(email)) {
            etEmailLogin.setError("Required");
            etEmailLogin.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPasswordLogin.setError("Required");
            etPasswordLogin.requestFocus();
            return;
        }

        progressDialog.show();

        cleanersRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressDialog.dismiss();
                Log.d(TAG, "DataSnapshot exists: " + snapshot.exists());
                Log.d(TAG, "DataSnapshot children count: " + snapshot.getChildrenCount());

                if (!snapshot.exists()) {
                    Toast.makeText(LoginActivity.this, "No account with that email", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean matched = false;
                for (DataSnapshot child : snapshot.getChildren()) {
                    Log.d(TAG, "Processing cleaner data...");

                    Cleaner cleaner = child.getValue(Cleaner.class);
                    if (cleaner != null) {
                        // Log all cleaner fields for debugging
                        Log.d(TAG, "Cleaner ID: " + cleaner.getCleanerId());
                        Log.d(TAG, "Cleaner Name: " + cleaner.getName());
                        Log.d(TAG, "Cleaner Email: " + cleaner.getEmail());

                        // Check if password matches: name + "@123"
                        String expectedPassword = cleaner.getName() + "@123";
                        Log.d(TAG, "Expected password: " + expectedPassword);
                        Log.d(TAG, "Actual password: " + password);

                        if (password.equals(expectedPassword)) {
                            matched = true;
                            Log.d(TAG, "Password matched! Starting CleanerHomeActivity...");

                            // Login successful
                            Toast.makeText(LoginActivity.this, "Login successful. Welcome " + cleaner.getName(), Toast.LENGTH_SHORT).show();

                            // Go to cleaner dashboard - use cleanerId field
                            Intent intent = new Intent(LoginActivity.this, CleanerHomeActivity.class);
                            intent.putExtra("cleanerId", cleaner.getCleanerId());
                            intent.putExtra("cleanerName", cleaner.getName());
                            Log.d(TAG, "Passing cleanerId: " + cleaner.getCleanerId());
                            startActivity(intent);
                            finish();
                            break;
                        } else {
                            Log.d(TAG, "Password mismatch");
                        }
                    } else {
                        Log.e(TAG, "Cleaner object is null");
                    }
                }

                if (!matched) {
                    Toast.makeText(LoginActivity.this, "Incorrect password. Format: name@123", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Log.e(TAG, "Database error: " + error.getMessage());
                Toast.makeText(LoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}