package com.azfar.falldemo;

import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ManageDevice extends AppCompatActivity {
    TextView triggerText1, triggerText2, triggerText3, fallDetectedText, txtCurrentUser;
    Button back;
    DatabaseReference mDatabase;
    ImageView imgView;

    private int darkerYellow = Color.rgb(255, 183, 51);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_device);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannel();
        }

        triggerText1 = findViewById(R.id.textViewTrigger1);
        triggerText2 = findViewById(R.id.textViewTrigger2);
        triggerText3 = findViewById(R.id.textViewTrigger3);
        back = findViewById(R.id.btnBackDevice);
        imgView = findViewById(R.id.imageView);
        fallDetectedText = findViewById(R.id.textViewFallDetected);
        txtCurrentUser = findViewById(R.id.txtCurrentUser);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });


        mDatabase.child("Trigger").child("Trigger_1").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String triggerData = dataSnapshot.getValue(String.class);
                if (triggerData != null) {
                    triggerText1.setText(triggerData);


                    if (triggerData.equals("WARNING 1 ACTIVE")) {

                        triggerText1.setTextColor(darkerYellow);
                    } else {

                        triggerText1.setTextColor(Color.BLACK);
                    }
                } else {
                    triggerText1.setText("Warning 1 Data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                triggerText1.setText("Error: " + databaseError.getMessage());
            }
        });

        mDatabase.child("Trigger").child("Trigger_2").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String triggerData = dataSnapshot.getValue(String.class);
                if (triggerData != null) {
                    triggerText2.setText(triggerData);


                    if (triggerData.equals("WARNING 2 ACTIVE")) {

                        triggerText2.setTextColor(darkerYellow);
                    } else {

                        triggerText2.setTextColor(Color.BLACK);
                    }
                } else {
                    triggerText2.setText("Warning 2 Data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                triggerText2.setText("Error: " + databaseError.getMessage());
            }
        });


        mDatabase.child("Trigger").child("Trigger_3").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String triggerData = dataSnapshot.getValue(String.class);
                if (triggerData != null) {
                    triggerText3.setText(triggerData);

                    if (triggerData.equals("WARNING 3 ACTIVE")) {

                        triggerText3.setTextColor(darkerYellow);
                    } else {

                        triggerText3.setTextColor(Color.BLACK);
                    }
                } else {
                    triggerText3.setText("Warning 3 Data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                triggerText3.setText("Error: " + databaseError.getMessage());
            }
        });


        mDatabase.child("kejatuhan").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String fallData = dataSnapshot.getValue(String.class);
                if (fallData != null) {

                    fallDetectedText.setText(fallData);


                    String finalMessage = "A Fall Has Been Detected!";
                    fetchUserIdAndNotify("Fall Detected!", finalMessage);


                    Log.d("FALL_DETECTION", "Fall Data: " + fallData);


                    if (fallData.equals("Fall detected with impact!")) {

                        imgView.setImageResource(R.drawable.slide);

                        fallDetectedText.setTextColor(Color.RED);
                    } else {

                        imgView.setImageResource(R.drawable.walking);

                        fallDetectedText.setTextColor(Color.BLACK);
                    }


                    Log.d("FALL_DETECTION", "Resource ID - slide: " + R.drawable.slide);
                    Log.d("FALL_DETECTION", "Resource ID - walking: " + R.drawable.walking);
                } else {
                    fallDetectedText.setText("Fall Data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                fallDetectedText.setText("Error: " + databaseError.getMessage());
            }
        });

        mDatabase.child("Trigger").child("Trigger_3").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String triggerData = dataSnapshot.getValue(String.class);
                if (triggerData != null) {
                    triggerText3.setText(triggerData);


                    if (triggerData.equals("Warning Activated")) {

                        triggerText3.setTextColor(Color.YELLOW);
                    } else {

                        triggerText3.setTextColor(Color.BLACK);
                    }
                } else {
                    triggerText3.setText("Warning 3 Data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                triggerText3.setText("Error: " + databaseError.getMessage());
            }
        });
    }

    public void goBack() {

        Intent intent = new Intent(this, userView1.class);
        startActivity(intent);
    }

    private void sendNotification(String title, String message) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            String channelId = "fall_detection_channel_id";


            int notificationIcon = R.drawable.slide;

            Notification.Builder builder = new Notification.Builder(this, channelId)
                    .setSmallIcon(notificationIcon)
                    .setContentTitle(title)
                    .setContentText(message);

            NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            notificationManager.notify(0, builder.build());
        } else {

            int notificationIcon = R.drawable.slide;

            Notification.Builder builder = new Notification.Builder(this)
                    .setSmallIcon(notificationIcon)
                    .setContentTitle(title)
                    .setContentText(message);

            NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            notificationManager.notify(0, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "fall_detection_channel_id";
            CharSequence channelName = "Fall Detection Channel";
            String channelDescription = "Channel for fall detection notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(channelDescription);


            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void fetchUserIdAndNotify(String title, String message) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        firestore.collection("UserData")
                .whereEqualTo("FallDetectionDeviceUsed", true)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);

                        String patientName = documentSnapshot.getString("Name");

                        if (patientName != null) {

                            txtCurrentUser.setText("Current User: " + patientName);


                            sendNotification(title, message + "  Patient: " + patientName);
                        }
                    } else {

                        txtCurrentUser.setText("Current User: None");


                        showAssignPatientPopup();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(ManageDevice.this, "Failed to fetch user data", Toast.LENGTH_SHORT).show();
                });
    }

    private void showAssignPatientPopup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Assign Patient");
        builder.setMessage("No patient is selected to use the device. Do you want to assign a patient now?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                Intent intent = new Intent(ManageDevice.this, PatientSelection.class);
                startActivity(intent);
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });

        builder.show();
    }
}