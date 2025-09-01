package com.example.resqher;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TipsForSafetyActivity extends AppCompatActivity {

    private RecyclerView tipsRecyclerView;
    private SafetyTipsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_tips);

        // Initialize RecyclerView
        tipsRecyclerView = findViewById(R.id.tipsRecyclerView);
        tipsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize tips data
        List<String> safetyTips = new ArrayList<>();
        safetyTips.add("Always stay aware of your surroundings.");
        safetyTips.add("Trust your instincts. If something feels off, leave the area.");
        safetyTips.add("Keep your phone charged and within reach.");
        safetyTips.add("Avoid walking alone in poorly lit areas.");
        safetyTips.add("Set up an emergency contact list.");

        // Set up the RecyclerView with the adapter
        adapter = new SafetyTipsAdapter(safetyTips);
        tipsRecyclerView.setAdapter(adapter);
    }
}
