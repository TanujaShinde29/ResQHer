package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VolunteerRegistrationActivity extends AppCompatActivity {

    EditText editTextName, editTextAadhar;
    Button btnSubmit;
    DatabaseReference databaseVolunteers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_volunteer_registration);

        editTextName = findViewById(R.id.editTextName);
        editTextAadhar = findViewById(R.id.editTextAadhar);
        btnSubmit = findViewById(R.id.btnSubmit);

        databaseVolunteers = FirebaseDatabase.getInstance().getReference("Volunteers");

        btnSubmit.setOnClickListener(v -> registerVolunteer());
    }

    private void registerVolunteer() {
        String name = editTextName.getText().toString().trim();
        String aadhar = editTextAadhar.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(aadhar)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (aadhar.length() != 12) {
            Toast.makeText(this, "Aadhar number must be 12 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = databaseVolunteers.push().getKey();
        Volunteer volunteer = new Volunteer(id, name, aadhar);
        databaseVolunteers.child(id).setValue(volunteer)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Volunteer Registered Successfully!", Toast.LENGTH_SHORT).show();

                    // Pass volunteer name to dashboard
                    Intent intent = new Intent(VolunteerRegistrationActivity.this, VolunteerDashboardActivity.class);
                    intent.putExtra("volunteer_name", name);
                    intent.putExtra("volunteer_id", id);
                    startActivity(intent);
                    finish();
                });
    }
}
