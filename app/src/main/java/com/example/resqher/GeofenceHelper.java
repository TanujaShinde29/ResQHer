package com.example.resqher;

import com.google.android.gms.location.Geofence;
import java.util.ArrayList;
import java.util.List;

public class GeofenceHelper {

    public static List<Geofence> getGeofenceList() {
        List<Geofence> geofenceList = new ArrayList<>();

        // Example high-risk locations (Replace with actual coordinates)
        geofenceList.add(new Geofence.Builder()
                .setRequestId("Swargate Bus Stand")
                .setCircularRegion(18.5018, 73.8636, 500) // Lat, Long, Radius in meters
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build());

        geofenceList.add(new Geofence.Builder()
                .setRequestId("Bopdev Ghat")
                .setCircularRegion(18.4242, 73.8576, 500)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build());

        geofenceList.add(new Geofence.Builder()
                .setRequestId("Akurdi")
                .setCircularRegion(18.649402548027535, 73.76133028853057,  500)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build());

        geofenceList.add(new Geofence.Builder()
                .setRequestId("DYPIU")
                .setCircularRegion(18.6457812, 73.7600846,  500)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build());

        return geofenceList;
    }
}

