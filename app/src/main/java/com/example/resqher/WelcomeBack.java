package com.example.resqher;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.ImageView;
import android.provider.MediaStore;
import android.graphics.Bitmap;
import android.app.Activity;
import android.util.Log;

public class WelcomeBack extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button signInButton, recognizeGenderButton;
    private FirebaseAuth firebaseAuth;
    private GestureView gestureView;  // Custom view for gesture detection

    private static final int CAMERA_REQUEST_CODE = 1001;
    private ImageView imageView;  // ImageView to show the captured image

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome_back);

        // Initialize FirebaseAuth
        firebaseAuth = FirebaseAuth.getInstance();

        // Bind UI elements
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        signInButton = findViewById(R.id.signInButton);
        imageView = findViewById(R.id.imageView); // ImageView to show captured image
        recognizeGenderButton = findViewById(R.id.genderRecognitionButton); // Recognize Gender button

        gestureView = findViewById(R.id.gestureArea);  // Binding the gesture view

        // Define gesture pattern listener
        gestureView.setOnGestureListener(new GestureView.OnGestureListener() {
            @Override
            public void onGestureDetected(String gesture) {
                if ("circle".equals(gesture)) {
                    Toast.makeText(WelcomeBack.this, "Circle gesture detected", Toast.LENGTH_SHORT).show();
                    showEmergencyOptionsDialog();
                } else if ("triangle".equals(gesture)) {
                    Toast.makeText(WelcomeBack.this, "Triangle gesture detected", Toast.LENGTH_SHORT).show();
                    // Add actions for triangle gesture if needed
                }
            }
        });

        signInButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(WelcomeBack.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Proceed with login
                firebaseAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(WelcomeBack.this, "Welcome Back", Toast.LENGTH_SHORT).show();

                                // Proceed to the DashboardActivity
                                Intent intent = new Intent(WelcomeBack.this, DashboardActivity.class);
                                startActivity(intent);
                            } else {
                                Toast.makeText(WelcomeBack.this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        recognizeGenderButton.setOnClickListener(v -> {
            // Open camera to capture image
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");
            imageView.setImageBitmap(photo);
            recognizeGender(photo);
        }
    }

    private void recognizeGender(Bitmap photo) {
        // Dummy implementation for gender recognition
        Log.d("GenderRecognition", "Processing image for gender recognition...");
        Toast.makeText(this, "Gender recognition in progress...", Toast.LENGTH_SHORT).show();

        // Simulating gender recognition result
        boolean isMale = Math.random() > 0.5;
        String gender = isMale ? "Male" : "Female";

        Toast.makeText(this, "Recognized Gender: " + gender, Toast.LENGTH_LONG).show();


        // Prevent login if recognized gender is male
        if (isMale) {
            Toast.makeText(this, "Login not allowed for male users", Toast.LENGTH_SHORT).show();
            signInButton.setEnabled(false); // Disable login button
        } else {
            signInButton.setEnabled(true); // Enable login button for female users
            Toast.makeText(this, "You may proceed with login", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmergencyOptionsDialog() {
        // Create a new AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Emergency Contact");

        // Define the options in the dialog
        String[] options = {"Police", "Ambulance", "Emergency Helpline"};

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Police
                    callEmergencyNumber("100"); // Replace with actual Police contact
                    break;
                case 1: // Ambulance
                    callEmergencyNumber("102"); // Replace with actual Ambulance contact
                    break;
                case 2: // Emergency Helpline
                    callEmergencyNumber("108"); // Replace with actual Emergency Helpline contact
                    break;
            }
        });

        // Show the dialog
        builder.show();
    }

    private void callEmergencyNumber(String number) {
        // Trigger an action to dial the emergency number
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number)); // Replace with the actual emergency number
        startActivity(intent);
    }
}
