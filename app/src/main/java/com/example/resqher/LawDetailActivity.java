package com.example.resqher;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LawDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_law_detail);

        // Get the LAW_ID passed through Intent
        String lawId = getIntent().getStringExtra("LAW_ID");

        // Get the TextView to display the law detail
        TextView lawDetailTextView = findViewById(R.id.law_detail_textview);

        // Set the appropriate law details based on the LAW_ID
        if (lawId != null) {
            switch (lawId) {
                case "1":
                    lawDetailTextView.setText("Law 1: Domestic Violence Act - This law addresses issues of domestic violence and provides protections for victims.");
                    break;
                case "2":
                    lawDetailTextView.setText("Law 2: Sexual Harassment at Workplace - This law ensures a safe working environment by protecting women from sexual harassment.");
                    break;
                case "3":
                    lawDetailTextView.setText("Law 3: Rape Laws - This law defines and punishes various forms of rape, ensuring justice for victims.");
                    break;
                default:
                    lawDetailTextView.setText("No law details available.");
                    break;
            }
        } else {
            Toast.makeText(this, "No law details found", Toast.LENGTH_SHORT).show();
        }
    }
}
