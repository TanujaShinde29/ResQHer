package com.example.resqher;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.os.Handler;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private static final int CALL_PERMISSION_REQUEST_CODE = 101;
    private static final int ADD_CONTACT_REQUEST_CODE = 102;
    private static final long LOCATION_UPDATE_INTERVAL = 60000; // 1 minute interval

    private RecyclerView trustedContactsRecyclerView;
    private FusedLocationProviderClient fusedLocationClient;
    private ImageView menuIcon;
    private List<Contact> trustedContacts = new ArrayList<>();
    private Contact selectedContact;  // Store full contact object

    private FirebaseFirestore db;
    private ContactsAdapter contactsAdapter;

    private Handler locationHandler;
    private Runnable locationRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ImageView dialogImage = findViewById(R.id.dialogImage);
        dialogImage.setOnClickListener(view -> {
            Intent intent = new Intent(DashboardActivity.this, LateArrivalActivity.class);
            startActivity(intent);
        });


        // Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        trustedContactsRecyclerView = findViewById(R.id.trusted_contacts_recycler_view);
        menuIcon = findViewById(R.id.menuIcon);
        Button safeModeButton = findViewById(R.id.safeModeButton);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        Button mapButton = findViewById(R.id.mapButton);
        mapButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, MapsActivity.class);
            startActivity(intent);
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        contactsAdapter = new ContactsAdapter(this, trustedContacts, new ContactsAdapter.OnContactClickListener() {
            @Override
            public void onContactClicked(Contact contact) {
                selectedContact = contact;
                Toast.makeText(DashboardActivity.this, "Selected: " + contact.getName(), Toast.LENGTH_SHORT).show();
            }
        });
        trustedContactsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        trustedContactsRecyclerView.setAdapter(contactsAdapter);


        // Fetch contacts from Firebase
        setupContactsSnapshotListener();

        // Set up menu icon click listener
        menuIcon.setOnClickListener(v -> showPopupMenu(v));

        // Trigger Help Button click listener
        findViewById(R.id.triggerHelpButton).setOnClickListener(v -> {
            if (selectedContact == null) {  // Check for full contact object
                Toast.makeText(this, "Please select a contact first!", Toast.LENGTH_SHORT).show();
                return;
            }
            triggerHelpToSelectedContact();
        });

        // InAppAid Button click listener to open the InAppAid page
        findViewById(R.id.InAppAidButton).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, InAppAidActivity.class); // Replace with your actual activity name
            startActivity(intent);
        });

        // Safe Mode button click listener
        safeModeButton.setOnClickListener(v -> activateSafeMode());


        // Set up BottomNavigationView
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home) {
                Toast.makeText(this, "Home Selected", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.emergency) {
                Intent intent = new Intent(DashboardActivity.this, EmergencyActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.tips) {
                Intent intent = new Intent(DashboardActivity.this, TipsActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.location) {
                Toast.makeText(this, "Location Sharing Selected", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.profile) {
                // ✅ Open ProfileActivity when "Profile" is clicked
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                return true;
            } else {
                return false;
            }
        });
    }



    private void setupContactsSnapshotListener() {
        db.collection("contacts").addSnapshotListener((snapshots, e) -> {
            if (e != null) {
                Log.e("DashboardActivity", "Snapshot listener error: " + e.getMessage());
                return;
            }

            for (DocumentChange dc : snapshots.getDocumentChanges()) {
                String docId = dc.getDocument().getId();
                Contact contact = dc.getDocument().toObject(Contact.class);
                contact.setId(docId); // Set the Firestore document ID

                switch (dc.getType()) {
                    case ADDED:
                        trustedContacts.add(contact);
                        break;
                    case MODIFIED:
                        for (int i = 0; i < trustedContacts.size(); i++) {
                            if (trustedContacts.get(i).getId().equals(docId)) {
                                trustedContacts.set(i, contact);
                                break;
                            }
                        }
                        break;
                    case REMOVED:
                        trustedContacts.removeIf(existingContact -> existingContact.getId().equals(docId));
                        break;
                }
            }
            contactsAdapter.notifyDataSetChanged();
        });
    }


    private void activateSafeMode() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        // Start sending location at intervals
        startLocationUpdates();
    }

    private void startLocationUpdates() {
        locationHandler = new Handler();
        locationRunnable = new Runnable() {
            @Override
            public void run() {
                fetchAndSaveLocation();
                locationHandler.postDelayed(this, LOCATION_UPDATE_INTERVAL); // Repeat every minute
            }
        };
        locationHandler.post(locationRunnable); // Start the updates
    }

    private void fetchAndSaveLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        long timestamp = System.currentTimeMillis();

                        // Save the location data to Firestore
                        saveLocationToFirestore(latitude, longitude, timestamp);
                    } else {
                        Log.e("DashboardActivity", "Location is null");
                        Toast.makeText(this, "Location unavailable, trying again...", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("DashboardActivity", "Error fetching location: " + e.getMessage());
                    Toast.makeText(this, "Error fetching location", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveLocationToFirestore(double latitude, double longitude, long timestamp) {
        UserLocation userLocation = new UserLocation(latitude, longitude, timestamp);
        db.collection("UserLocations")
                .add(userLocation)
                .addOnSuccessListener(documentReference -> {
                    Log.d("DashboardActivity", "Location saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e("DashboardActivity", "Error saving location: " + e.getMessage());
                });
    }

    private void triggerHelpToSelectedContact() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        String message = "Emergency! I am at latitude: " + latitude + ", longitude: " + longitude;
                        Log.d("DashboardActivity", "Location: " + latitude + ", " + longitude);

                        // Call and send SMS to the selected contact
                        sendSMSToSelectedContact(message);
                        callSelectedContact();
                    } else {
                        Log.e("DashboardActivity", "Location is null");
                        Toast.makeText(this, "Location unavailable, trying again...", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("DashboardActivity", "Error fetching location: " + e.getMessage());
                    Toast.makeText(this, "Error fetching location", Toast.LENGTH_SHORT).show();
                });
    }

    private void sendSMSToSelectedContact(String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(selectedContact.getPhone(), null, message, null, null);
            Toast.makeText(this, "SMS sent to " + selectedContact.getPhone(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("DashboardActivity", "Failed to send SMS: " + e.getMessage());
            Toast.makeText(this, "Failed to send SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void callSelectedContact() {
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + selectedContact.getPhone()));
            startActivity(callIntent);
        } catch (Exception e) {
            Log.e("DashboardActivity", "Failed to initiate call: " + e.getMessage());
            Toast.makeText(this, "Failed to initiate call", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        MenuInflater inflater = popupMenu.getMenuInflater();
        inflater.inflate(R.menu.menu_dashboard, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.add_contact) {
                // Open Contacts activity
                Intent contactsIntent = new Intent(DashboardActivity.this, AddContactActivity.class);
                startActivity(contactsIntent);
                return true;
            } else if (id == R.id.menu_action_settings) {
                // Open Settings activity
                Intent settingsIntent = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(settingsIntent);
                return true;
            } else if (id == R.id.menu_action_logout) {
                // Handle Logout
                logoutUser();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }





    private void logoutUser() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
        Intent logoutIntent = new Intent(DashboardActivity.this, WelcomeBack.class);
        logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(logoutIntent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationHandler != null) {
            locationHandler.removeCallbacks(locationRunnable); // Stop location updates
        }
    }
}
