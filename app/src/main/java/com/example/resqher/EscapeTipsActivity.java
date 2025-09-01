package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class EscapeTipsActivity extends AppCompatActivity {

    // Declare TIP_ID as a constant
    public static final String TIP_ID = "TIP_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escape_tips);
    }

    // This method can be used to navigate to a specific tip's details
    public void navigateToTipDetail(View view) {
        Intent intent = new Intent(EscapeTipsActivity.this, TipsActivity.class);

        if (view.getId() == R.id.card_tip1) {
            intent.putExtra(TIP_ID, "1");
        } else if (view.getId() == R.id.card_tip2) {
            intent.putExtra(TIP_ID, "2");
        } else if (view.getId() == R.id.card_tip3) {
            intent.putExtra(TIP_ID, "3");
        }

        startActivity(intent);
    }
}
