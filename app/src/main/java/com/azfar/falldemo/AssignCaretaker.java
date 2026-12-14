package com.azfar.falldemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.azfar.falldemo.Login;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class AssignCaretaker extends AppCompatActivity {

    EditText emailEditText;
    TextView resetMessageTextView;
    Button btnAssign;
    ImageButton close;

    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_caretaker);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        emailEditText = findViewById(R.id.emailEditText);
        resetMessageTextView = findViewById(R.id.reset_message);
        btnAssign = findViewById(R.id.btnAssign);
        close = findViewById(R.id.closela);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AssignCaretaker.this, adminLogin.class);
                startActivity(intent);
            }
        });

        btnAssign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = emailEditText.getText().toString().trim();


                if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(AssignCaretaker.this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                    return;
                }

                assignCaretakerRole(email);
            }
        });
    }

    private void assignCaretakerRole(String email) {

        firestore.collection("Users")
                .whereEqualTo("Email", email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {

                            DocumentSnapshot userSnapshot = task.getResult().getDocuments().get(0);
                            String userId = userSnapshot.getId();


                            firestore.collection("Users").document(userId)
                                    .update("UserRole", "Caretaker")
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> updateTask) {
                                            if (updateTask.isSuccessful()) {
                                                resetMessageTextView.setVisibility(View.VISIBLE);
                                                Toast.makeText(AssignCaretaker.this, "User assigned as Caretaker successfully.", Toast.LENGTH_SHORT).show();

                                                Intent intent = new Intent(AssignCaretaker.this, adminLogin.class);
                                                startActivity(intent);
                                                finish();
                                            } else {
                                                String errorMessage = updateTask.getException() != null ? updateTask.getException().getMessage() : "Unknown error";
                                                Log.e("FirestoreError", "Error updating user role: " + errorMessage);
                                                Toast.makeText(AssignCaretaker.this, "Failed to assign user as Caretaker: " + errorMessage, Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                        } else {

                            Toast.makeText(AssignCaretaker.this, "User not found with the provided email", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
