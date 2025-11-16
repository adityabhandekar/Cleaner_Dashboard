//// SignupActivity.java
//package com.example.cleaner_dashboard;
//
//import android.app.ProgressDialog;
//import android.content.Intent;
//import android.os.Bundle;
//import android.text.TextUtils;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.google.firebase.database.*;
//
//import java.security.MessageDigest;
//import java.security.NoSuchAlgorithmException;
//import java.util.Locale;
//
//public class SignupActivity extends AppCompatActivity {
//
//    private EditText etName, etEmail, etPhone, etPassword;
//    private Button btnSignup;
//    private TextView tvHaveAccount;
//    private DatabaseReference cleanersRef;
//    private ProgressDialog progressDialog;
//
//    // IMPORTANT: put your DB URL here
//    private static final String DB_URL = "https://miniproject-1fe84-default-rtdb.firebaseio.com/";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_signup);
//        etName = findViewById(R.id.etName);
//        etEmail = findViewById(R.id.etEmail);
//        etPhone = findViewById(R.id.etPhone);
//        etPassword = findViewById(R.id.etPassword);
//        btnSignup = findViewById(R.id.btnSignup);
//        tvHaveAccount = findViewById(R.id.tvHaveAccount);
//
//        progressDialog = new ProgressDialog(this);
//        progressDialog.setMessage("Please wait...");
//
//        // Initialize DB reference with your DB URL
//        cleanersRef = FirebaseDatabase.getInstance(DB_URL).getReference("cleaners");
//
//        btnSignup.setOnClickListener(v -> attemptSignup());
//
//        tvHaveAccount.setOnClickListener(v -> {
//            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
//            finish();
//        });
//    }
//
//    private void attemptSignup() {
//        String name = etName.getText().toString().trim();
//        String email = etEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
//        String phone = etPhone.getText().toString().trim();
//        String password = etPassword.getText().toString();
//
//        if (TextUtils.isEmpty(name)) { etName.setError("Required"); etName.requestFocus(); return; }
//        if (TextUtils.isEmpty(email)) { etEmail.setError("Required"); etEmail.requestFocus(); return; }
//        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Invalid email"); etEmail.requestFocus(); return; }
//        if (TextUtils.isEmpty(password) || password.length() < 6) { etPassword.setError("Min 6 chars"); etPassword.requestFocus(); return; }
//
//        progressDialog.show();
//
//        // Check if email already exists
//        cleanersRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
//            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
//                if (snapshot.exists()) {
//                    progressDialog.dismiss();
//                    etEmail.setError("Email already used");
//                    etEmail.requestFocus();
//                } else {
//                    // create new cleaner
//                    String id = cleanersRef.push().getKey();
//                    String passHash = sha256(password);
//                    Cleaner cleaner = new Cleaner(id, name, email, phone, passHash);
//                    if (id == null) {
//                        progressDialog.dismiss();
//                        Toast.makeText(SignupActivity.this, "Error creating id", Toast.LENGTH_SHORT).show();
//                        return;
//                    }
//                    cleanersRef.child(id).setValue(cleaner).addOnCompleteListener(task -> {
//                        progressDialog.dismiss();
//                        if (task.isSuccessful()) {
//                            Toast.makeText(SignupActivity.this, "Signup successful", Toast.LENGTH_SHORT).show();
//                            // go to login or main screen
//                            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
//                            finish();
//                        } else {
//                            Toast.makeText(SignupActivity.this, "Signup failed: " + task.getException(), Toast.LENGTH_SHORT).show();
//                        }
//                    });
//                }
//            }
//            @Override public void onCancelled(@NonNull DatabaseError error) {
//                progressDialog.dismiss();
//                Toast.makeText(SignupActivity.this, "DB error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    private String sha256(String base) {
//        try{
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hash = digest.digest(base.getBytes("UTF-8"));
//            StringBuilder hexString = new StringBuilder();
//            for (byte b : hash) {
//                String hex = Integer.toHexString(0xff & b);
//                if(hex.length() == 1) hexString.append('0');
//                hexString.append(hex);
//            }
//            return hexString.toString();
//        } catch(Exception ex){
//            return "";
//        }
//    }
//}
