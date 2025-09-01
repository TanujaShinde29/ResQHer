package com.example.resqher;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Switch sosToggle;
    private static final String PREFS_NAME = "GestureSOSPrefs";
    private static final String SOS_ENABLED_KEY = "sos_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize the toggle switch
        sosToggle = findViewById(R.id.sos_toggle);

        // Load the saved toggle state from SharedPreferences
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isSOSActive = preferences.getBoolean(SOS_ENABLED_KEY, false);
        sosToggle.setChecked(isSOSActive); // Set the state of the toggle to saved state

        // Listen for toggle changes
        sosToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save the new state to SharedPreferences
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(SOS_ENABLED_KEY, isChecked); // Save toggle state
            editor.apply();

            // Show a Toast indicating whether SOS is enabled or disabled
            String status = isChecked ? "enabled" : "disabled";
            Toast.makeText(SettingsActivity.this, "Gesture SOS " + status, Toast.LENGTH_SHORT).show();
        });
    }
}
