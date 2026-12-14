package com.azfar.falldemo;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class signup extends AppCompatActivity {

    Button RegButton, BackButton;
    TextInputEditText etEmail, etPassword, etPassword2;
    ProgressBar progressBar;
    FirebaseAuth mAuth;
    FirebaseFirestore firestore;

    private static final String DEFAULT_USER_ROLE = "Normal User";

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {

            String userId = currentUser.getUid();
            DocumentReference userRef = firestore.collection("Users").document(userId);
            userRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String userRole = documentSnapshot.getString("UserRole");
                    if ("Normal User".equals(userRole)) {
                        Intent normalUserIntent = new Intent(getApplicationContext(), NormalUserView.class);
                        startActivity(normalUserIntent);
                        finish();
                    } else {

                        Toast.makeText(signup.this, "Redirecting to Normal User view.", Toast.LENGTH_SHORT).show();
                        Intent normalUserIntent = new Intent(getApplicationContext(), NormalUserView.class);
                        startActivity(normalUserIntent);
                        finish();
                    }
                } else {

                    Toast.makeText(signup.this, "User document not found.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        RegButton = findViewById(R.id.buttonsignup);
        etEmail = findViewById(R.id.emailtext);
        etPassword = findViewById(R.id.password);
        progressBar = findViewById(R.id.progressbar);
        BackButton = findViewById(R.id.backbtn);
        etPassword2 = findViewById(R.id.password2);

        BackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), Login.class);
                startActivity(intent);
                finish();
            }
        });

        RegButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressBar.setVisibility(View.VISIBLE);
                String email, password, confirmPassword;
                email = etEmail.getText().toString();
                password = etPassword.getText().toString();
                confirmPassword = etPassword2.getText().toString();

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
                    Toast.makeText(signup.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    return;
                }

                if (password.length() < 8 || !Pattern.compile(".*[0-9].*").matcher(password).find() || !Pattern.compile(".*[a-zA-Z].*").matcher(password).find()) {
                    Toast.makeText(signup.this, "Password must be at least 8 characters long and contain a combination of letters and numbers", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(signup.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    return;
                }

                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(createAccountTask -> {
                            progressBar.setVisibility(View.GONE);

                            if (createAccountTask.isSuccessful()) {

                                FirebaseUser newUser = createAccountTask.getResult().getUser();

                                storeUserDetailsInFirestore(email, "Normal User", newUser);

                                Toast.makeText(signup.this, "Account Created", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(getApplicationContext(), Login.class);
                                startActivity(intent);
                                finish();
                            } else {
                                handleSignUpError(createAccountTask);
                            }
                        });

            }
        });
    }

    private void handleSignUpError(Task<AuthResult> createAccountTask) {
        if (createAccountTask.getException() != null && createAccountTask.getException() instanceof FirebaseAuthException) {
            FirebaseAuthException firebaseAuthException = (FirebaseAuthException) createAccountTask.getException();
            String errorCode = firebaseAuthException.getErrorCode();
            if ("ERROR_EMAIL_ALREADY_IN_USE".equals(errorCode)) {
                Toast.makeText(signup.this, "Email is already registered", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(signup.this, "Authentication failed: " + firebaseAuthException.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(signup.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void storeUserDetailsInFirestore(String email, String userType, FirebaseUser user) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("Email", email);
        userData.put("UserRole", userType);

        firestore.collection("Users").document(user.getUid())
                .set(userData)
                .addOnSuccessListener(documentReference -> {

                })
                .addOnFailureListener(e -> {

                });
    }


}