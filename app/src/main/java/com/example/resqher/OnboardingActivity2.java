package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;

public class OnboardingActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboarding2); // Ensure XML filename matches

        // Initialize Lottie Animation
        LottieAnimationView lottieAnimation = findViewById(R.id.lottieAnimation);

        // Navigate to next onboarding screen when animation is clicked
        lottieAnimation.setOnClickListener(v -> {
            Intent intent = new Intent(OnboardingActivity2.this, OnboardingActivity3.class);
            startActivity(intent);
            finish();
        });
    }
}
