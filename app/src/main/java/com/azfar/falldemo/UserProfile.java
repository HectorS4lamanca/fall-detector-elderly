package com.azfar.falldemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class UserProfile extends AppCompatActivity {

    private Button btnEditProfile;
    private TextView txtName, txtIc, txtPhoneNum, txtUsername, txtEmail;
    private ImageView imgUserProfile;
    private String caretakerDocumentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        ImageButton closeButton = findViewById(R.id.closeEvnt);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        txtName = findViewById(R.id.txtName);
        txtIc = findViewById(R.id.txtIc);
        txtPhoneNum = findViewById(R.id.txtPhoneNum);
        txtUsername = findViewById(R.id.txtUsername);
        txtEmail = findViewById(R.id.txtEmail);
        imgUserProfile = findViewById(R.id.imgUser);

        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToUserView1();
            }
        });

        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                navigateToUpdateUserProfile();
            }
        });


        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            caretakerDocumentId = user.getUid();
            Log.d("UserProfile", "Authenticated User UID: " + caretakerDocumentId);

            String userEmail = user.getEmail();
            txtEmail.setText(userEmail);


            loadCaretakerData(userEmail);
        } else {

        }
    }

    private void loadCaretakerData(final String userEmail) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Log.d("UserProfile", "Loading Caretaker data for document ID: " + caretakerDocumentId);


        DocumentReference caretakerRef = firestore.collection("Caretaker").document(caretakerDocumentId);

        caretakerRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {

                        Caretaker caretaker = document.toObject(Caretaker.class);
                        Log.d("UserProfile", "Retrieved Caretaker: " + caretaker.toString());
                        displayCaretakerData(caretaker);


                        updateCaretakerEmail(caretakerRef, userEmail);
                    } else {
                        Log.d("UserProfile", "No such document");
                    }
                } else {
                    Log.e("UserProfile", "Error getting document", task.getException());
                }
            }
        });
    }

    private void updateCaretakerEmail(DocumentReference caretakerRef, String userEmail) {

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("userEmail", userEmail);

        caretakerRef.update(updateData)
                .addOnSuccessListener(aVoid -> Log.d("UserProfile", "Caretaker email updated successfully"))
                .addOnFailureListener(e -> Log.e("UserProfile", "Failed to update caretaker email", e));
    }

    private void navigateToUpdateUserProfile() {
        Intent intent = new Intent(this, UpdateUserProfile.class);
        intent.putExtra("userId", caretakerDocumentId);
        startActivity(intent);
        finish();
    }

    private void navigateToUserView1() {
        Intent intent = new Intent(this, userView1.class);
        startActivity(intent);
        finish();
    }

    private void displayCaretakerData(Caretaker caretaker) {
        if (caretaker != null) {
            Log.d("UserProfile", "Displaying Caretaker Data: " + caretaker.toString());


            txtName.setText(caretaker.getName());
            txtIc.setText(caretaker.getIc());
            txtPhoneNum.setText(caretaker.getPhoneNumber());
            txtUsername.setText(caretaker.getUsername());

            if (caretaker.getImageUrl() != null && !caretaker.getImageUrl().isEmpty()) {
                Picasso.get().load(caretaker.getImageUrl()).into(imgUserProfile);
            }
        }
    }
}
