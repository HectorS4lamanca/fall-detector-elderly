package com.azfar.falldemo;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class userView1 extends AppCompatActivity {

    FirebaseAuth auth;
    Button button, regPatientBtn, manageDeviceBtn, patientBtn, btnProfile;

    FirebaseUser user;
    DatabaseReference databaseReference;
    DatabaseReference patientsReference;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_view1);

        auth = FirebaseAuth.getInstance();
        button = findViewById(R.id.button);
        regPatientBtn = findViewById(R.id.regPatientBtn);
        manageDeviceBtn = findViewById(R.id.manageDeviceBtn);
        btnProfile = findViewById(R.id.btnProfile);
        patientBtn = findViewById(R.id.patientBtn);
        user = auth.getCurrentUser();


        databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        CollectionReference caretakerCollection = firestore.collection("Caretaker");

        patientsReference = FirebaseDatabase.getInstance().getReference("registered_patients");

        if (user == null) {
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        } else {

            caretakerCollection.document(user.getUid()).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot documentSnapshot = task.getResult();
                            if (documentSnapshot.exists()) {

                            } else {

                                showRegisterDetailsPopup();
                            }
                        } else {

                            Log.e("userView1", "Error checking Caretaker data", task.getException());

                        }
                    });
        }

        regPatientBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(userView1.this, DaftarUser.class);
                startActivity(intent);
                finish();
            }
        });

        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(userView1.this, UserProfile.class);
                startActivity(intent);
                finish();
            }
        });

        manageDeviceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), ManageDevice.class);
                startActivity(intent);
                finish();
            }
        });

        patientBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), PatientSelection.class);
                startActivity(intent);
                finish();
            }
        });

        if (user == null) {
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        } else {

            databaseReference.child(user.getUid()).child("username").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    String username = dataSnapshot.getValue(String.class);

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                    Log.e("userView1", "Error retrieving username", databaseError.toException());

                }
            });

        }

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLogoutConfirmationDialog();
            }
        });
    }

    private void showRegisterDetailsPopup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("You need to register your details first.")
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(getApplicationContext(), UserRegistration.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .setCancelable(false)
                .create()
                .show();
    }

    public void closeResetPasswordPage(View view) {
        showLogoutConfirmationDialog();
    }

    public void openPatientDetailsActivity() {
        Intent intent = new Intent(userView1.this, PatientDetails.class);
        startActivity(intent);
    }

    private void showLogoutConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(getApplicationContext(), Login.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .create()
                .show();
    }
}