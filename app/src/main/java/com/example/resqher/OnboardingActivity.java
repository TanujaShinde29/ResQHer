package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboarding1); // Make sure your XML file name matches

        // Initialize Views
        ImageView onboardingImage = findViewById(R.id.onboardingImage);
        TextView onboardingTitle = findViewById(R.id.onboardingTitle);
        TextView onboardingDescription = findViewById(R.id.onboardingDescription);

        // Example: Navigate to next onboarding screen (if needed)
        onboardingImage.setOnClickListener(v -> {
            Intent intent = new Intent(OnboardingActivity.this, OnboardingActivity2.class);
            startActivity(intent);
            finish();
        });
    }
}
