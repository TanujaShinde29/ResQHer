package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;  // 🔹 Import Log for Debugging
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView userName, userEmail;
    private ImageView profileImage;
    private Button editProfileBtn, logoutBtn;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 🔹 Initialize UI components
        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        profileImage = findViewById(R.id.profileImage);
        editProfileBtn = findViewById(R.id.editProfileBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        // 🔹 Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            Log.d("ProfileActivity", "User ID: " + user.getUid()); // ✅ Debug Log: User ID
            userEmail.setText(user.getEmail());

            // 🔹 Fetch User Data from Firestore
            db.collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Log.d("ProfileActivity", "User document found in Firestore ✅"); // ✅ User Exists
                            userName.setText(documentSnapshot.getString("name"));

                            // 🔹 Load Profile Image
                            String profileUrl = documentSnapshot.getString("profileImage");
                            if (profileUrl != null && !profileUrl.isEmpty()) {
                                Glide.with(this).load(profileUrl).into(profileImage);
                                Log.d("ProfileActivity", "Profile image loaded: " + profileUrl); // ✅ Profile Image Loaded
                            } else {
                                Log.d("ProfileActivity", "No profile image found ⚠️"); // ⚠️ No Profile Image
                            }
                        } else {
                            Log.e("ProfileActivity", "User document NOT found in Firestore! ❌"); // ❌ No Firestore Data
                        }
                    })
                    .addOnFailureListener(e -> Log.e("ProfileActivity", "Firestore Error: " + e.getMessage())); // ❌ Firestore Fetch Error
        } else {
            Log.e("ProfileActivity", "No user logged in! Redirecting to login ❌"); // ❌ No User Logged In
            Toast.makeText(this, "Please log in first!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, WelcomeBack.class));
            finish();
        }

        // 🔹 Edit Profile Button
        editProfileBtn.setOnClickListener(view -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        // 🔹 Logout Button
        logoutBtn.setOnClickListener(view -> {
            mAuth.signOut();
            Toast.makeText(ProfileActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, WelcomeBack.class));
            finish();
        });
    }
}
