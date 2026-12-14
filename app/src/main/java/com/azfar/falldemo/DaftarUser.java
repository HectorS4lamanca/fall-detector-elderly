package com.azfar.falldemo;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class DaftarUser extends AppCompatActivity {

    private EditText fullNameEditText, diseaseEditText, ageEditText, icNoEditText;
    private Button registerButton, backbtn;
    private ImageView imageView;

    private FirebaseFirestore firestore;
    private StorageReference storageReference;

    private Uri imageUri;

    private ProgressBar progressBar;

    private final ActivityResultLauncher<Intent> openImagePicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        Uri uri = data.getData();
                        imageView.setImageURI(uri);
                        imageUri = uri;

                        findViewById(R.id.textView13).setVisibility(View.GONE);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_user);

        firestore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference();

        fullNameEditText = findViewById(R.id.fullname);
        diseaseEditText = findViewById(R.id.disease);
        ageEditText = findViewById(R.id.age);
        icNoEditText = findViewById(R.id.icno);
        registerButton = findViewById(R.id.register);
        backbtn = findViewById(R.id.backbtn);
        imageView = findViewById(R.id.imageView3);

        progressBar = findViewById(R.id.progressbar);

        imageView.setOnClickListener(v -> openImagePicker());

        backbtn.setOnClickListener(v -> goBack());

        registerButton.setOnClickListener(v -> registerPatient());
    }

    private void goBack() {
        Intent intent = new Intent(this, userView1.class);
        startActivity(intent);
    }

    private void checkDuplicateUser(String icNo, OnDuplicateCheckListener listener) {
        firestore.collection("UserData")
                .whereEqualTo("IC", icNo)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().size() > 0) {

                            listener.onDuplicateFound();
                        } else {

                            listener.onDuplicateNotFound();
                        }
                    } else {

                        listener.onDuplicateNotFound();
                    }
                });
    }

    private void registerPatient() {
        String fullName = fullNameEditText.getText().toString().trim();
        String disease = diseaseEditText.getText().toString().trim();
        String age = ageEditText.getText().toString().trim();
        String icNo = icNoEditText.getText().toString().trim();


        if (fullName.isEmpty() || disease.isEmpty() || age.isEmpty() || icNo.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }


        if (icNo.length() != 12) {
            Toast.makeText(this, "IC number must be exactly 12 characters", Toast.LENGTH_SHORT).show();
            return;
        }


        if (imageUri == null) {
            Toast.makeText(this, "Please Insert Patient Image", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        checkDuplicateUser(icNo, new OnDuplicateCheckListener() {
            @Override
            public void onDuplicateFound() {

                progressBar.setVisibility(View.GONE);

                Toast.makeText(DaftarUser.this, "User with the same IC number already exists", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDuplicateNotFound() {

                checkPatientLimitAndRegisterUser(fullName, disease, age, icNo);
            }
        });
    }

    private void fetchCaretakerDetailsAndRegisterPatient(String fullName, String disease, String age, String icNo) {

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {

            String caretakerEmail = currentUser.getEmail();


            firestore.collection("Caretaker")
                    .whereEqualTo("userEmail", caretakerEmail)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {

                            String caretakerUsername = queryDocumentSnapshots.getDocuments().get(0).getString("username");

                            String caretakerName = queryDocumentSnapshots.getDocuments().get(0).getString("name");

                            registerUser(fullName, disease, age, icNo, caretakerEmail, caretakerUsername, caretakerName);
                        } else {

                            Toast.makeText(DaftarUser.this, "Caretaker details not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(DaftarUser.this, "Failed to fetch caretaker details", Toast.LENGTH_SHORT).show();
                    });
        } else {

            Toast.makeText(DaftarUser.this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }


    private void checkPatientLimitAndRegisterUser(String fullName, String disease, String age, String icNo) {

        checkPatientLimit(icNo, new OnPatientLimitCheckListener() {
            @Override
            public void onLimitExceeded() {

                Toast.makeText(DaftarUser.this, "You have reached the maximum limit of registered patients", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLimitNotExceeded() {

                fetchCaretakerDetailsAndRegisterPatient(fullName, disease, age, icNo);
            }
        });
    }


    private void checkPatientLimit(String userEmail, OnPatientLimitCheckListener listener) {
        firestore.collection("UserData")
                .whereEqualTo("UserEmail", userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int numberOfPatients = task.getResult().size();

                        if (numberOfPatients >= 3) {
                            listener.onLimitExceeded();
                        } else {
                            listener.onLimitNotExceeded();
                        }
                    } else {
                        // Handle errors
                        listener.onLimitNotExceeded();
                    }
                });
    }

    private void registerUser(String fullName, String disease, String age, String icNo, String caretakerEmail, String caretakerUsername, String caretakerName) {

        StorageReference imageRef = storageReference.child("images/" + System.currentTimeMillis() + "_image.jpg");
        if (imageUri != null) {
            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {

                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {

                            Map<String, Object> patientData = new HashMap<>();
                            patientData.put("Name", fullName);
                            patientData.put("Disease", disease);
                            patientData.put("Age", age);
                            patientData.put("IC", icNo);
                            patientData.put("CaretakerEmail", caretakerEmail);
                            patientData.put("CaretakerUsername", caretakerUsername);
                            patientData.put("CaretakerName", caretakerName);
                            patientData.put("ImageUrl", uri.toString());

                            firestore.collection("UserData")
                                    .add(patientData)
                                    .addOnSuccessListener(documentReference -> {
                                        Toast.makeText(DaftarUser.this, "Patient Registered", Toast.LENGTH_SHORT).show();
                                        goBack();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(DaftarUser.this, "Failed to register patient", Toast.LENGTH_SHORT).show();
                                    });
                        });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(DaftarUser.this, "Image upload failed", Toast.LENGTH_SHORT).show();
                    });
        }
    }


    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        openImagePicker.launch(intent);
    }

    interface OnDuplicateCheckListener {
        void onDuplicateFound();

        void onDuplicateNotFound();
    }

    interface OnPatientLimitCheckListener {
        void onLimitExceeded();

        void onLimitNotExceeded();
    }
}
