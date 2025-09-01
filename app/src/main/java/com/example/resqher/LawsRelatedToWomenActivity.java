package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LawsRelatedToWomenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laws_related_to_women);
    }

    // This method is used to navigate to the law detail page
    public void navigateToLawDetail(View view) {
        Intent intent = new Intent(LawsRelatedToWomenActivity.this, LawDetailActivity.class);

        // Passing Law ID based on the clicked card

        if (view.getId() == R.id.card_law1) {
            intent.putExtra("LAW_ID", "1");  // Law 1: Domestic Violence Act
        } else if (view.getId() == R.id.card_law2) {
            intent.putExtra("LAW_ID", "2");  // Law 2: Sexual Harassment at Workplace
        } else if (view.getId() == R.id.card_law3) {
            intent.putExtra("LAW_ID", "3");  // Law 3: Rape Laws
        } else {
            Toast.makeText(this, "Invalid selection", Toast.LENGTH_SHORT).show();
            return;
        }

        startActivity(intent);

    }
}
