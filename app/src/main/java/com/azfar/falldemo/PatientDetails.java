package com.azfar.falldemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class PatientDetails extends AppCompatActivity {
    private TextView txtFullname, txtIC, txtAge, txtDisease, txtCareName;
    private ImageView imgPatient;
    private Button back, update;
    private FirebaseFirestore firestore;
    private ListenerRegistration listenerRegistration;
    private CheckBox checkBoxCaretaker;
    private String selectedPatientId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        txtFullname = findViewById(R.id.txtFullname);
        txtIC = findViewById(R.id.txtIC);
        txtAge = findViewById(R.id.txtAge);
        txtDisease = findViewById(R.id.txtDisease);
        txtCareName = findViewById(R.id.txtCareName);
        imgPatient = findViewById(R.id.imgPatient);
        back = findViewById(R.id.back);
        update = findViewById(R.id.btnupdate);
        checkBoxCaretaker = findViewById(R.id.checkBoxCaretaker);

        firestore = FirebaseFirestore.getInstance();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("patientId")) {
            String patientId = intent.getStringExtra("patientId");
            selectedPatientId = patientId;

            listenerRegistration = firestore.collection("UserData")
                    .document(patientId)
                    .addSnapshotListener((documentSnapshot, e) -> {
                        if (e != null) {

                            return;
                        }

                        if (documentSnapshot != null && documentSnapshot.exists()) {

                            String fullname = documentSnapshot.getString("Name");
                            String icNumber = documentSnapshot.getString("IC");
                            Object ageObj = documentSnapshot.get("Age");
                            Long age = null;

                            if (ageObj instanceof Long) {
                                age = (Long) ageObj;
                            } else if (ageObj instanceof Integer) {
                                age = ((Integer) ageObj).longValue();
                            } else if (ageObj instanceof String) {
                                try {
                                    age = Long.parseLong((String) ageObj);
                                } catch (NumberFormatException ex) {

                                }
                            }

                            String disease = documentSnapshot.getString("Disease");
                            String caretakerName = documentSnapshot.getString("CaretakerName");
                            String imageUrl = documentSnapshot.getString("ImageUrl");


                            txtFullname.setText((fullname != null ? fullname : ""));
                            txtIC.setText((icNumber != null ? icNumber : ""));
                            txtAge.setText((age != null ? String.valueOf(age) : ""));
                            txtDisease.setText((disease != null ? disease : ""));


                            if (imageUrl != null) {
                                Glide.with(this)
                                        .load(imageUrl)
                                        .into(imgPatient);
                            }


                            if (txtCareName == null) {
                                Log.e("PatientDetails", "txtCareName is null");
                            } else {

                                txtCareName.setText((caretakerName != null ? caretakerName : "Unknown"));
                            }


                            fetchAndDisplayCaretakerData(documentSnapshot.getString("caretakerId"));


                            Boolean isDeviceUsed = documentSnapshot.getBoolean("FallDetectionDeviceUsed");
                            if (isDeviceUsed != null) {
                                checkBoxCaretaker.setChecked(isDeviceUsed);
                            }
                        }
                    });

            checkBoxCaretaker.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {

                    updateFallDetectionDeviceUsage(selectedPatientId, true);


                    uncheckCheckBoxForOtherPatients(selectedPatientId);
                } else {

                    updateFallDetectionDeviceUsage(selectedPatientId, false);
                }
            });

            back.setOnClickListener(view -> {
                Intent backIntent = new Intent(getApplicationContext(), PatientSelection.class);
                startActivity(backIntent);
                finish();
            });

            update.setOnClickListener(view -> openUpdateActivity(patientId));
        } else {

            Toast.makeText(this, "Patient ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void fetchAndDisplayCaretakerData(String caretakerId) {
        if (caretakerId != null) {
            firestore.collection("Caretaker")
                    .document(caretakerId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot caretakerDocument = task.getResult();
                            if (caretakerDocument.exists()) {

                                String caretakerName = caretakerDocument.getString("name");

                                txtCareName.setText((caretakerName != null ? caretakerName : "Unknown"));
                            }
                        }
                    });
        }
    }

    private void updateFallDetectionDeviceUsage(String patientId, boolean isDeviceUsed) {
        DocumentReference userDocRef = firestore.collection("UserData").document(patientId);

        userDocRef
                .update("FallDetectionDeviceUsed", isDeviceUsed)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Fall Detection Device Usage updated successfully"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error updating Fall Detection Device Usage", e));
    }

    private void uncheckCheckBoxForOtherPatients(String currentPatientId) {

        firestore.collection("UserData")
                .whereNotEqualTo("patientId", currentPatientId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String otherPatientId = document.getId();


                        updateFallDetectionDeviceUsage(otherPatientId, false);
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error fetching patient data", e));
    }

    private void openUpdateActivity(String patientId) {
        Intent intent = new Intent(this, UpdatePatient.class);
        intent.putExtra("patientId", patientId);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}
