package com.azfar.falldemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class UpdateUserProfile extends AppCompatActivity {

    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private String userId;

    private ImageView imgUserProfile;

    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_user_profile);

        userId = getIntent().getStringExtra("userId");

        ImageButton closeButton = findViewById(R.id.closeEvnt1);
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToUserProfile();
            }
        });

        fetchUserData(userId);

        Button updateProfileButton = findViewById(R.id.btnEditProfile2);
        updateProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });

        imgUserProfile = findViewById(R.id.dImage);

        progressBar = findViewById(R.id.progressbar);
    }

    private void fetchUserData(String userId) {

        firestore.collection("Caretaker")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {

                        String name = documentSnapshot.getString("name");
                        String ic = documentSnapshot.getString("ic");
                        String phoneNum = documentSnapshot.getString("phoneNumber");
                        String username = documentSnapshot.getString("username");
                        String email = documentSnapshot.getString("userEmail");


                        String imageUrl = documentSnapshot.getString("imageUrl");
                        loadImage(imageUrl);

                        updateUIWithData(name, ic, phoneNum, username, email);
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(UpdateUserProfile.this, "Failed to fetch user data", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateUIWithData(String name, String ic, String phoneNum, String username, String email) {

        TextView txtName = findViewById(R.id.txtName);
        TextView txtIc = findViewById(R.id.txtIc);
        EditText txtPhoneNum = findViewById(R.id.txtPhoneNum);
        EditText txtUsername = findViewById(R.id.txtUsername);
        TextView txtEmail = findViewById(R.id.txtEmail);

        txtName.setText(name);
        txtIc.setText(ic);
        txtPhoneNum.setText(phoneNum);
        txtUsername.setText(username);
        txtEmail.setText(email);
    }

        private void loadImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .into(imgUserProfile);
        }
    }

    private void navigateToUserProfile() {
        Intent intent = new Intent(this, UserProfile.class);
        startActivity(intent);
        finish();
    }

    private void updateProfile() {

        String updatedPhoneNum = ((EditText) findViewById(R.id.txtPhoneNum)).getText().toString();
        String updatedUsername = ((EditText) findViewById(R.id.txtUsername)).getText().toString();

        progressBar.setVisibility(View.VISIBLE);


        firestore.collection("Caretaker")
                .document(userId)
                .update(
                        "phoneNumber", updatedPhoneNum,
                        "username", updatedUsername
                )
                .addOnSuccessListener(aVoid -> {

                    Toast.makeText(UpdateUserProfile.this, "Profile Updated", Toast.LENGTH_SHORT).show();

                    navigateToUserProfile();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(UpdateUserProfile.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                })
                .addOnCompleteListener(task -> {

                    progressBar.setVisibility(View.GONE);
                });
    }

}
