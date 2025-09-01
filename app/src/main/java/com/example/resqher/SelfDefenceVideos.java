package com.example.resqher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SelfDefenceVideos extends AppCompatActivity {

    private Button buttonVideo1;
    private Button buttonVideo2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_self_defence_videos);

        // Initialize buttons
        buttonVideo1 = findViewById(R.id.button_video1);
        buttonVideo2 = findViewById(R.id.button_video2);

        // Set click listeners for buttons
        buttonVideo1.setOnClickListener(this::openYouTubeVideo);
        buttonVideo2.setOnClickListener(this::openYouTubeVideo);
    }

    // Open YouTube video by URL
    public void openYouTubeVideo(View view) {
        String videoUrl = "";

        // Set video URL based on the button clicked
        if (view.getId() == R.id.button_video1) {
            videoUrl = "https://youtu.be/cHwdNwGV_-I?si=Vfv18AXOBGKUTPPq"; // Example Video 1
        } else if (view.getId() == R.id.button_video2) {
            videoUrl = "https://youtu.be/HZPsxDo08dA?si=n-E-3oQNVFMpBYEN"; // Example Video 2
        }

        // Open video URL in browser or YouTube app
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl));
        startActivity(intent);
    }
}
