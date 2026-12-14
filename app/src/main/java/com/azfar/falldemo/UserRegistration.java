package com.azfar.falldemo;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class UserRegistration extends AppCompatActivity {

    private EditText txtName, txtIc, txtPhoneNum, txtUsername;
    private Button btnSaveProfile;
    private ImageView imgUser;
    private ProgressBar progressBar;
    private TextView insertImageText;
    private Uri imageUri;

    FirebaseAuth auth = FirebaseAuth.getInstance();
    FirebaseUser user = auth.getCurrentUser();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_registration);

        txtName = findViewById(R.id.txtName);
        txtIc = findViewById(R.id.txtIc);
        txtPhoneNum = findViewById(R.id.txtPhoneNum);
        txtUsername = findViewById(R.id.txtUsername);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        imgUser = findViewById(R.id.imgUser);
        progressBar = findViewById(R.id.progressbar);
        insertImageText = findViewById(R.id.insertImage);

        imgUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        btnSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name = txtName.getText().toString().trim();
                String ic = txtIc.getText().toString().trim();
                String phoneNum = txtPhoneNum.getText().toString().trim();
                String username = txtUsername.getText().toString().trim();


                if (name.isEmpty() || ic.isEmpty() || phoneNum.isEmpty() || username.isEmpty() || imageUri == null) {

                    Toast.makeText(UserRegistration.this, "Please fill in all fields and select an image", Toast.LENGTH_SHORT).show();
                    return;
                }


                if (ic.length() != 12) {
                    Toast.makeText(UserRegistration.this, "IC number must be exactly 12 digits", Toast.LENGTH_SHORT).show();
                    return;
                }


                if (!TextUtils.isDigitsOnly(phoneNum)) {
                    Toast.makeText(UserRegistration.this, "Phone number must contain only numbers", Toast.LENGTH_SHORT).show();
                    return;
                }

                Caretaker caretaker = new Caretaker(name, ic, phoneNum, username);

                saveCaretakerData(caretaker);
            }
        });
    }

    private void saveCaretakerData(Caretaker caretaker) {

        progressBar.setVisibility(View.VISIBLE);

        insertImageText.setVisibility(View.GONE);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        StorageReference imageRef = storageReference.child("images/" + System.currentTimeMillis() + "_image.jpg");


        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {

                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {

                        caretaker.setImageUrl(uri.toString());

                        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                        if (currentUser != null) {

                            String userEmail = currentUser.getEmail();

                            caretaker.setUserEmail(userEmail);

                            firestore.collection("Caretaker")
                                    .document(user.getUid())
                                    .set(caretaker)
                                    .addOnSuccessListener(documentReference -> {

                                        progressBar.setVisibility(View.GONE);

                                        Toast.makeText(UserRegistration.this, "Profile Saved", Toast.LENGTH_SHORT).show();
                                        navigateToUserProfile();
                                    })
                                    .addOnFailureListener(e -> {

                                        progressBar.setVisibility(View.GONE);

                                        Toast.makeText(UserRegistration.this, "Failed to save profile", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Toast.makeText(UserRegistration.this, "User not authenticated", Toast.LENGTH_SHORT).show();

                            progressBar.setVisibility(View.GONE);
                        }
                    });
                })
                .addOnFailureListener(e -> {

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(UserRegistration.this, "Image upload failed", Toast.LENGTH_SHORT).show();
                });
    }


    private void navigateToUserProfile() {

        Intent intent = new Intent(UserRegistration.this, UserProfile.class);
        startActivity(intent);
        finish();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {

            imageUri = data.getData();
            imgUser.setImageURI(imageUri);

            insertImageText.setVisibility(View.GONE);
        }
    }
}
