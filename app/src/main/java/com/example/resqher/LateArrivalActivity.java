package com.example.resqher;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.text.InputType;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.Calendar;

public class LateArrivalActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private static final int SMS_PERMISSION_REQUEST = 2;

    private TimePicker expectedTimePicker;
    private EditText destinationInput; // Change AutoCompleteTextView to EditText
    private Button setArrivalTimeButton, setDestinationButton;
    private Calendar expectedArrivalTime;
    private TextView expectedTimeText;

    private double destinationLat, destinationLon;
    private String destination = "";

    private FusedLocationProviderClient fusedLocationClient;
    private final Handler handler = new Handler();
    private final Runnable locationChecker = new Runnable() {
        @Override
        public void run() {
            getCurrentLocation();
            handler.postDelayed(this, 30000); // Check location every 30 seconds
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_late_arrival);

        expectedTimeText = findViewById(R.id.expected_time_text);
        expectedTimePicker = findViewById(R.id.expected_time_picker);
        destinationInput = findViewById(R.id.destination_input);
        setArrivalTimeButton = findViewById(R.id.set_arrival_time_button);
        setDestinationButton = findViewById(R.id.set_destination_button);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestLocationPermission();

        setDestinationButton.setOnClickListener(v -> showLocationDialog());

        createNotificationChannel();

        setArrivalTimeButton.setOnClickListener(v -> {
            int hour = expectedTimePicker.getHour();
            int minute = expectedTimePicker.getMinute();

            expectedArrivalTime = Calendar.getInstance();
            expectedArrivalTime.set(Calendar.HOUR_OF_DAY, hour);
            expectedArrivalTime.set(Calendar.MINUTE, minute);
            expectedArrivalTime.set(Calendar.SECOND, 0);

            handler.post(locationChecker); // Start location tracking
        });
    }

    private void showLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Destination");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);

        EditText latInput = new EditText(this);
        latInput.setHint("Enter Latitude");
        latInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(latInput);

        EditText lonInput = new EditText(this);
        lonInput.setHint("Enter Longitude");
        lonInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(lonInput);

        builder.setView(layout);

        builder.setPositiveButton("Set", (dialog, which) -> {
            String latStr = latInput.getText().toString().trim();
            String lonStr = lonInput.getText().toString().trim();

            if (!latStr.isEmpty() && !lonStr.isEmpty()) {
                try {
                    destinationLat = Double.parseDouble(latStr);
                    destinationLon = Double.parseDouble(lonStr);
                    destination = "Lat: " + destinationLat + ", Lon: " + destinationLon;
                    destinationInput.setText(destination);
                    Toast.makeText(this, "Destination Set!", Toast.LENGTH_SHORT).show();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid coordinates. Try again.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please enter both Latitude and Longitude!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    checkArrival(latitude, longitude);
                }
            }
        });
    }

    private void checkArrival(double currentLat, double currentLon) {
        float[] results = new float[1];
        Location.distanceBetween(currentLat, currentLon, destinationLat, destinationLon, results);

        float distanceInMeters = results[0];
        if (distanceInMeters < 50) {
            Toast.makeText(this, "You have arrived at your destination!", Toast.LENGTH_SHORT).show();
            handler.removeCallbacks(locationChecker);
        } else if (Calendar.getInstance().after(expectedArrivalTime)) {
            sendLateArrivalNotification();
        }
    }

    private void sendLateArrivalNotification() {
        if (destination.isEmpty()) {
            destination = "your set location";
        }
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Notification notification = new NotificationCompat.Builder(this, "late_arrival_channel")
                .setContentTitle("Late Arrival Alert!")
                .setContentText("You are late to reach " + destination)
                .setSmallIcon(R.drawable.ic_late)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();
        notificationManager.notify(1, notification);
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("late_arrival_channel",
                    "Late Arrival Notifications", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Alerts for late arrival");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
