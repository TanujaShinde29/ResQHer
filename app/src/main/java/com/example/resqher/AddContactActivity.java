package com.example.resqher;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class AddContactActivity extends AppCompatActivity {
    private EditText contactNameEditText, contactNumberEditText;
    private Button saveContactButton;

    private FirebaseFirestore db; // Firebase Firestore instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Bind UI elements
        contactNameEditText = findViewById(R.id.contactNameEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);
        saveContactButton = findViewById(R.id.saveContactButton);

        // Set up click listener
        saveContactButton.setOnClickListener(v -> saveContact());
    }

    private void saveContact() {
        String contactName = contactNameEditText.getText().toString().trim();
        String contactNumber = contactNumberEditText.getText().toString().trim();

        // Validate inputs
        if (contactName.isEmpty()) {
            Toast.makeText(this, "Please enter the contact name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (contactNumber.isEmpty() || !contactNumber.matches("\\d{10}")) { // Adjust regex for your requirements
            Toast.makeText(this, "Please enter a valid 10-digit contact number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare contact object
        Contact contact = new Contact(contactName, contactNumber);

        // Save to Firebase Firestore
        db.collection("contacts")
                .add(contact)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AddContactActivity.this, "Contact saved!", Toast.LENGTH_SHORT).show();
                    // Pass the result back
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("contactName", contactName);
                    resultIntent.putExtra("contactNumber", contactNumber);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AddContactActivity.this, "Error saving contact: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    e.printStackTrace(); // Log error for debugging
                });
    }
}
