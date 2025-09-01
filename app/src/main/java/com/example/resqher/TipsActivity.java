package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class TipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activty_tips);
    }

    // Navigate to "Tips for Women's Safety" page
    public void navigateToTipsForSafety(View view) {
        Intent intent = new Intent(TipsActivity.this, TipsForSafetyActivity.class);
        startActivity(intent);
    }

    // Navigate to "Self Defence Videos" page
    public void navigateToSelfDefenceVideos(View view) {
        Intent intent = new Intent(TipsActivity.this, SelfDefenceVideos.class);
        startActivity(intent);
    }

    // Navigate to "Tips to Escape from Threat" page
    public void navigateToEscapeTips(View view) {
        Intent intent = new Intent(TipsActivity.this, EscapeTipsActivity.class);
        startActivity(intent);
    }

    // Navigate to "Laws Related to Women" page
    public void navigateToLawsRelatedToWomen(View view) {
        Intent intent = new Intent(TipsActivity.this, LawsRelatedToWomenActivity.class);
        startActivity(intent);
    }
}
