package com.example.resqher;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editName, editEmail, editPhone;
    private ImageView profileImage, changeProfilePic;
    private Button saveBtn;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseDatabase realtimeDb;
    private FirebaseStorage storage;
    private Uri selectedImageUri;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        profileImage = findViewById(R.id.profileImage);
        changeProfilePic = findViewById(R.id.changeProfilePic);
        saveBtn = findViewById(R.id.saveBtn);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        realtimeDb = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating Profile...");
        progressDialog.setCancelable(false);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            loadUserData(user.getUid());
        }

        changeProfilePic.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        saveBtn.setOnClickListener(view -> updateProfile());
    }

    private void loadUserData(String userId) {
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        editName.setText(documentSnapshot.getString("name"));
                        editEmail.setText(mAuth.getCurrentUser().getEmail());
                        editPhone.setText(documentSnapshot.getString("phone"));

                        String profileUrl = documentSnapshot.getString("profileImage");
                        if (profileUrl != null && !profileUrl.isEmpty()) {
                            Glide.with(this).load(profileUrl).into(profileImage);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                    Log.e("EditProfile", "Error loading profile", e);
                });
    }

    private void updateProfile() {
        String newName = editName.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", newName);
        userMap.put("phone", newPhone);
        userMap.put("email", user.getEmail());

        if (selectedImageUri != null) {
            uploadProfileImage(user.getUid(), userMap);
        } else {
            saveUserProfile(user.getUid(), userMap);
        }
    }

    private void uploadProfileImage(String userId, Map<String, Object> userMap) {
        StorageReference fileRef = storage.getReference("profile_pictures").child(userId + ".jpg");
        fileRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> {
                            userMap.put("profileImage", uri.toString());
                            saveUserProfile(userId, userMap);
                        })
                        .addOnFailureListener(e -> {
                            progressDialog.dismiss();
                            Toast.makeText(this, "Failed to get image URL", Toast.LENGTH_SHORT).show();
                            Log.e("EditProfile", "Error getting image URL", e);
                        }))
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                    Log.e("EditProfile", "Error uploading image", e);
                });
    }

    private void saveUserProfile(String userId, Map<String, Object> userMap) {
        db.collection("users").document(userId).set(userMap)
                .addOnSuccessListener(aVoid -> {
                    DatabaseReference realtimeRef = realtimeDb.getReference("users").child(userId);
                    realtimeRef.setValue(userMap)
                            .addOnSuccessListener(aVoid1 -> {
                                progressDialog.dismiss();
                                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(EditProfileActivity.this, ProfileActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                progressDialog.dismiss();
                                Toast.makeText(this, "Error updating Realtime Database", Toast.LENGTH_SHORT).show();
                                Log.e("EditProfile", "Error updating Realtime Database", e);
                            });
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Error updating Firestore", Toast.LENGTH_SHORT).show();
                    Log.e("EditProfile", "Error updating Firestore", e);
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            profileImage.setImageURI(selectedImageUri);
        }
    }
}
