package com.azfar.falldemo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class PatientSelection extends AppCompatActivity {

    private PatientAdapter patientAdapter;
    private List<Patient> patients;
    private ViewPager viewPager;
    private Button btnViewDetails;
    private Button backButton;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_selection);

        viewPager = findViewById(R.id.viewPager);
        btnViewDetails = findViewById(R.id.btnViewDetails);
        backButton = findViewById(R.id.backButton);

        patients = new ArrayList<>();
        patientAdapter = new PatientAdapter(this, patients);
        viewPager.setAdapter(patientAdapter);


        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        progressDialog.show();

        fetchPatientData();

        btnViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (patients.isEmpty()) {

                    Toast.makeText(PatientSelection.this, "No patients registered", Toast.LENGTH_SHORT).show();
                } else {

                    int currentPosition = viewPager.getCurrentItem();
                    Patient selectedPatient = patients.get(currentPosition);

                    Intent intent = new Intent(PatientSelection.this, PatientDetails.class);
                    intent.putExtra("patientId", selectedPatient.getUserId());
                    startActivity(intent);
                }
            }
        });


        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(PatientSelection.this, userView1.class);
                startActivity(intent);
            }
        });
    }

    private void fetchPatientData() {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();


        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String caretakerEmail = currentUser.getEmail();


            firestore.collection("UserData")
                    .whereEqualTo("CaretakerEmail", caretakerEmail)
                    .get()
                    .addOnCompleteListener(task -> {

                        if (!isFinishing()) {

                            if (progressDialog != null && progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                        }

                        if (task.isSuccessful()) {
                            patients.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                try {

                                    String userId = document.getId();
                                    String fullName = document.getString("Name");
                                    String disease = document.getString("Disease");
                                    String age = document.getString("Age");
                                    String icNo = document.getString("IC");
                                    String imageUrl = document.getString("ImageUrl");


                                    patients.add(new Patient(userId, fullName, disease, age, icNo, imageUrl));
                                } catch (Exception e) {
                                    Log.e("PatientSelection", "Error parsing document: " + document.getId(), e);
                                }
                            }

                            if (patients.isEmpty()) {

                                Toast.makeText(PatientSelection.this, "No patients registered", Toast.LENGTH_SHORT).show();
                            } else {

                                List<Patient> limitedPatients = patients.subList(0, Math.min(patients.size(), 3));


                                patientAdapter.setPatients(limitedPatients);
                                patientAdapter.notifyDataSetChanged();
                            }
                        } else {

                            Log.e("PatientSelection", "Error getting documents: ", task.getException());
                        }
                    });
        } else {

            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }


}
