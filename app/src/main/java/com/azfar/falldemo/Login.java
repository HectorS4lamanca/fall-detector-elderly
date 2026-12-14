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
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {

    Button loginButton;
    TextInputEditText etEmail, etPassword;
    ProgressBar progressBar, buttonProgressBar;
    FirebaseAuth mAuth;
    FirebaseFirestore firestore;

    String adminEmail = "admin@gmail.com";
    String adminPassword = "abc123";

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

                    if (userRole != null) {

                        if (userRole.equals("Caretaker")) {
                            Toast.makeText(getApplicationContext(), "Welcome Caretaker", Toast.LENGTH_SHORT).show();
                            Intent caretakerIntent = new Intent(getApplicationContext(), userView1.class);
                            startActivity(caretakerIntent);
                            finish();
                        } else if (userRole.equals("Normal User")) {
                            Toast.makeText(getApplicationContext(), "Normal User Login Successfully", Toast.LENGTH_SHORT).show();
                            Intent normalUserIntent = new Intent(getApplicationContext(), NormalUserView.class);
                            startActivity(normalUserIntent);
                            finish();
                        } else {

                            Toast.makeText(Login.this, "Unsupported user role.", Toast.LENGTH_SHORT).show();
                        }
                    } else {

                        Toast.makeText(Login.this, "User not found.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginButton = findViewById(R.id.buttonlogin);
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        etEmail = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        progressBar = findViewById(R.id.progressbar2);
        buttonProgressBar = findViewById(R.id.buttonProgressBar);
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                buttonProgressBar.setVisibility(View.VISIBLE);

                String email, password;
                email = etEmail.getText().toString();
                password = etPassword.getText().toString();

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(Login.this, "Enter Email", Toast.LENGTH_SHORT).show();

                    buttonProgressBar.setVisibility(View.GONE);
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(Login.this, "Enter Password", Toast.LENGTH_SHORT).show();

                    buttonProgressBar.setVisibility(View.GONE);
                    return;
                }

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {

                                buttonProgressBar.setVisibility(View.GONE);

                                if (task.isSuccessful()) {
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    String userId = user.getUid();


                                    if (email.equals(adminEmail)) {

                                        Toast.makeText(getApplicationContext(), "Admin Login Successfully", Toast.LENGTH_SHORT).show();
                                        Intent adminIntent = new Intent(getApplicationContext(), adminLogin.class);
                                        startActivity(adminIntent);
                                        finish();
                                    } else {

                                        DocumentReference userRef = firestore.collection("Users").document(userId);
                                        userRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                            @Override
                                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                if (documentSnapshot.exists()) {
                                                    String userRole = documentSnapshot.getString("UserRole");

                                                    if (userRole != null) {

                                                        if (userRole.equals("Caretaker")) {
                                                            Toast.makeText(getApplicationContext(), "Welcome Caretaker", Toast.LENGTH_SHORT).show();
                                                            Intent caretakerIntent = new Intent(getApplicationContext(), userView1.class);
                                                            startActivity(caretakerIntent);
                                                            finish();
                                                        } else if (userRole.equals("Normal User")) {
                                                            Toast.makeText(getApplicationContext(), "Normal User Login Successfully", Toast.LENGTH_SHORT).show();
                                                            Intent normalUserIntent = new Intent(getApplicationContext(), NormalUserView.class);
                                                            startActivity(normalUserIntent);
                                                            finish();
                                                        } else {

                                                            Toast.makeText(Login.this, "Unsupported user role.", Toast.LENGTH_SHORT).show();
                                                        }
                                                    } else {

                                                        Toast.makeText(Login.this, "Welcome User", Toast.LENGTH_SHORT).show();
                                                        Intent normalUserIntent = new Intent(getApplicationContext(), NormalUserView.class);
                                                        startActivity(normalUserIntent);
                                                        finish();
                                                    }
                                                } else {

                                                    Toast.makeText(Login.this, "User document not found.", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                                    }
                                } else {
                                    Toast.makeText(Login.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }

    public void openSignUpPage(View view) {
        Intent intent = new Intent(this, signup.class);
        startActivity(intent);
    }

    public void openResetPasswordPage(View view) {
        Intent intent = new Intent(this, resetPassword.class);
        startActivity(intent);
    }
}
