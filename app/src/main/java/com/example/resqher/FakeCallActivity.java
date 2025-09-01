package com.example.resqher;

import android.app.Activity;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

public class FakeCallActivity extends Activity {

    private ImageButton declineButton;
    private ImageButton acceptButton;
    private ImageView callerImage;
    private TextView callingText;
    private TextView callerName;
    private MediaPlayer mediaPlayer;
    private Ringtone ringtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fake_call);

        // Initialize Views
        declineButton = findViewById(R.id.decline_button);
        acceptButton = findViewById(R.id.accept_button);
        callerImage = findViewById(R.id.profile_image);
        callingText = findViewById(R.id.calling_text);
        callerName = findViewById(R.id.caller_name);

        // Set caller info (you can make these customizable)
        callerImage.setImageResource(R.drawable.default_caller_image); // Set a default image
        callerName.setText("DAD"); // Set a default name

        // Set call status
        callingText.setText("Calling...");

        // Play the default ringtone when the fake call is triggered
        Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE); // Get the default ringtone URI
        ringtone = RingtoneManager.getRingtone(this, ringtoneUri); // Get the ringtone object
        ringtone.play(); // Start playing the default ringtone

        // Set Decline Button functionality
        declineButton.setOnClickListener(v -> {
            // Stop the ringtone when declined
            if (ringtone.isPlaying()) {
                ringtone.stop();
            }
            finish(); // Close the activity on decline
        });

        // Set Accept Button functionality
        acceptButton.setOnClickListener(v -> {
            // Stop the ringtone when accepted
            if (ringtone.isPlaying()) {
                ringtone.stop();
            }

            // Start playing custom call audio (optional, you can replace this with your audio file)
            mediaPlayer = MediaPlayer.create(this, R.raw.fake_call_audio); // Your custom audio
            mediaPlayer.start(); // Start playing custom audio

            // Update UI for accepted call
            callingText.setText("Connected...");
            // You can add additional functionality for when the call is accepted
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release the media player resources when the activity is destroyed
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        // Stop the ringtone if it's still playing
        if (ringtone.isPlaying()) {
            ringtone.stop();
        }
    }
}
