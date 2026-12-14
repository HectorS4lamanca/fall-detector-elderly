package com.azfar.falldemo;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class UpdatePatient extends AppCompatActivity {
    private EditText etFullname, etIC, etAge, etDisease, etPhoneNum;
    private Button btnUpdate, btnDel;
    private FirebaseFirestore firestore;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_patient);

        etFullname = findViewById(R.id.etFullname);
        etIC = findViewById(R.id.etIC);
        etAge = findViewById(R.id.etAge);
        etPhoneNum = findViewById(R.id.etPhoneNum);
        etDisease = findViewById(R.id.etDisease);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDel = findViewById(R.id.btnDel);

        firestore = FirebaseFirestore.getInstance();

        patientId = getIntent().getStringExtra("patientId");

        fetchAndPopulateData();

        btnDel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showDeleteConfirmationDialog();
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                updatePatientData();
            }
        });
    }

    private void fetchAndPopulateData() {
        firestore.collection("UserData")
                .document(patientId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {

                        String fullname = documentSnapshot.getString("Name");
                        String icNumber = documentSnapshot.getString("IC");


                        Object ageObj = documentSnapshot.get("Age");
                        String age = "";
                        if (ageObj instanceof Long) {
                            age = String.valueOf((Long) ageObj);
                        } else if (ageObj instanceof String) {
                            age = (String) ageObj;
                        }

                        String phoneNum = documentSnapshot.getString("Caretaker Phone Number");
                        String disease = documentSnapshot.getString("Disease");


                        etFullname.setText(fullname);
                        etIC.setText(icNumber);
                        etAge.setText(age);
                        etPhoneNum.setText(phoneNum);
                        etDisease.setText(disease);
                    }
                })
                .addOnFailureListener(e -> {

                });
    }

    private void updatePatientData() {
        String updatedFullname = etFullname.getText().toString();
        String updatedIC = etIC.getText().toString();
        String updatedAge = etAge.getText().toString();
        String updatedPhoneNum = etPhoneNum.getText().toString();
        String updatedDisease = etDisease.getText().toString();


        firestore.collection("UserData")
                .document(patientId)
                .update(
                        "Name", updatedFullname,
                        "IC", updatedIC,
                        "Age", updatedAge,
                        "Caretaker Phone Number", updatedPhoneNum,
                        "Disease", updatedDisease

                )
                .addOnSuccessListener(aVoid -> {

                    showToast("Patient updated successfully");


                    finish();
                })
                .addOnFailureListener(e -> {

                    showToast("Failed to update patient");


                });
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Deletion");
        builder.setMessage("Are you sure you want to delete " + etFullname.getText().toString() + "?");


        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {

                deletePatientData();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {

                dialog.dismiss();
            }
        });


        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deletePatientData() {
        firestore.collection("UserData")
                .document(patientId)
                .delete()
                .addOnSuccessListener(aVoid -> {

                    showToast("Patient deleted successfully");


                    goBack();
                })
                .addOnFailureListener(e -> {

                    showToast("Failed to delete patient");

                });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void goBack() {

        Intent intent = new Intent(this, userView1.class);
        startActivity(intent);
        finish();
    }
}
