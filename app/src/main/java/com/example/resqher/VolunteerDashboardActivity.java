package com.example.resqher;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class VolunteerDashboardActivity extends AppCompatActivity {

    private TextView welcomeText, levelText, mission1, mission2;
    private ProgressBar xpProgressBar;
    private ImageView badge1, badge2, badge3;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    private final int MAX_XP = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_volunteer_dashboard);

        // Firebase init
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Ensure user is logged in
        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        welcomeText = findViewById(R.id.welcomeText);
        levelText = findViewById(R.id.levelText);
        xpProgressBar = findViewById(R.id.xpProgressBar);
        badge1 = findViewById(R.id.b1);
        badge2 = findViewById(R.id.b2);
        badge3 = findViewById(R.id.b4);
        mission1 = findViewById(R.id.mission1);
        mission2 = findViewById(R.id.mission2);

        loadVolunteerData();
    }

    private void loadVolunteerData() {
        DocumentReference docRef = db.collection("volunteers").document(userId);

        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {

                String name = documentSnapshot.getString("name");
                long helpedCount = documentSnapshot.getLong("helpedCount") != null ? documentSnapshot.getLong("helpedCount") : 0;
                long level = documentSnapshot.getLong("level") != null ? documentSnapshot.getLong("level") : 1;
                long xp = documentSnapshot.getLong("xp") != null ? documentSnapshot.getLong("xp") : 0;

                welcomeText.setText("Welcome, " + (name != null ? name : "Volunteer") + " 👋");

                int xpInt = (int) xp;
                xpProgressBar.setMax(MAX_XP);
                xpProgressBar.setProgress(xpInt);
                levelText.setText("Level " + level + " | XP: " + xpInt + "/" + MAX_XP);

                mission1.setText("✅ You’ve helped " + helpedCount + " users today");
                mission2.setText("🔗 Refer new volunteers to earn more XP!");

                setBadgeImage(documentSnapshot, "badge1", badge1, R.drawable.b1);
                setBadgeImage(documentSnapshot, "badge2", badge2, R.drawable.b2);
                setBadgeImage(documentSnapshot, "badge3", badge3, R.drawable.b4);

            } else {
                Toast.makeText(this, "Volunteer profile not found.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading data.", Toast.LENGTH_SHORT).show()
        );
    }

    private void setBadgeImage(DocumentSnapshot doc, String badgeKey, ImageView badgeView, int unlockedDrawable) {
        Boolean isUnlocked = doc.getBoolean("badges." + badgeKey);
        if (Boolean.TRUE.equals(isUnlocked)) {
            badgeView.setImageResource(unlockedDrawable);
        } else {
            badgeView.setImageResource(R.drawable.lock);
        }
    }
}
