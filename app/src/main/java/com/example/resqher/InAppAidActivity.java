package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;


public class InAppAidActivity extends AppCompatActivity {

    private RecyclerView helpersRecyclerView;
    private Button triggerFakeCallButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_in_app_aid);

        // Initialize views
        triggerFakeCallButton = findViewById(R.id.triggerFakeCallButton);
        TextView registerVolunteerLink = findViewById(R.id.registerVolunteerLink);

        // Set up trigger fake call button
        triggerFakeCallButton.setOnClickListener(v -> triggerFakeCall());

        // Set up volunteer registration click
        registerVolunteerLink.setOnClickListener(v -> {
            Intent intent = new Intent(InAppAidActivity.this, VolunteerRegistrationActivity.class);
            startActivity(intent);
        });
    }


    private void triggerFakeCall() {
        // Show a toast message
        Toast.makeText(this, "Fake Call Triggered", Toast.LENGTH_SHORT).show();

        // Start the FakeCallActivity to simulate the fake call screen
        Intent intent = new Intent(InAppAidActivity.this, FakeCallActivity.class);
        startActivity(intent);
    }
}
