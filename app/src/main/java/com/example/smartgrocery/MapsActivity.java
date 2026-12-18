
package com.example.smartgrocery;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.CircularBounds;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.api.net.SearchNearbyRequest;

import java.util.Arrays;
import java.util.List;

import android.util.Log;
import com.google.android.gms.common.api.ApiException;
import com.google.android.libraries.places.api.net.PlacesStatusCodes;

public class MapsActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private PlacesClient placesClient;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                    getApplicationContext(),
                    getString(R.string.maps_api_key)
            );
        }

        placesClient = Places.createClient(this);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        enableUserLocation();
    }

    private void enableUserLocation() {
        boolean finePermission =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarsePermission =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!finePermission && !coarsePermission) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST_CODE
            );
            return;
        }

        try {
            googleMap.setMyLocationEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);
            getCurrentLocation();
        } catch (SecurityException e) {
            Toast.makeText(
                    this,
                    "Location permission is required.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void getCurrentLocation() {
        boolean finePermission =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarsePermission =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!finePermission && !coarsePermission) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng userLocation = new LatLng(
                                location.getLatitude(),
                                location.getLongitude()
                        );

                        googleMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        userLocation,
                                        15f
                                )
                        );

                        searchNearbyStores(location);
                    } else {
                        Toast.makeText(
                                MapsActivity.this,
                                "Location unavailable. Set a location in the emulator and try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                MapsActivity.this,
                                "Could not get location: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void searchNearbyStores(Location location) {
        LatLng center = new LatLng(
                location.getLatitude(),
                location.getLongitude()
        );

        List<Place.Field> placeFields = Arrays.asList(
                Place.Field.DISPLAY_NAME,
                Place.Field.LOCATION
        );

        CircularBounds searchArea =
                CircularBounds.newInstance(center, 5000.0);

        SearchNearbyRequest request =
                SearchNearbyRequest.builder(searchArea, placeFields)
                        .setIncludedTypes(Arrays.asList(
                                "supermarket",
                                "grocery_store"
                        ))
                        .setMaxResultCount(20)
                        .setRankPreference(
                                SearchNearbyRequest.RankPreference.DISTANCE
                        )
                        .build();

        placesClient.searchNearby(request)
                .addOnSuccessListener(response -> {
                    googleMap.clear();

                    googleMap.addMarker(
                            new MarkerOptions()
                                    .position(center)
                                    .title("Your Location")
                    );

                    int storeCount = 0;

                    for (Place place : response.getPlaces()) {
                        if (place.getLocation() != null) {
                            LatLng storeLocation = place.getLocation();
                            String storeName = place.getDisplayName();

                            googleMap.addMarker(
                                    new MarkerOptions()
                                            .position(storeLocation)
                                            .title(
                                                    storeName != null
                                                            ? storeName
                                                            : "Grocery Store"
                                            )
                            );

                            storeCount++;
                        }
                    }

                    Toast.makeText(
                            MapsActivity.this,
                            storeCount + " nearby stores found",
                            Toast.LENGTH_LONG
                    ).show();
                })
                .addOnFailureListener(exception -> {

                    String errorDetails = exception.getMessage();

                    if (exception instanceof ApiException) {

                        ApiException apiException =
                                (ApiException) exception;

                        int errorCode = apiException.getStatusCode();

                        String errorName =
                                PlacesStatusCodes.getStatusCodeString(errorCode);

                        String statusMessage =
                                apiException.getStatusMessage();

                        errorDetails =
                                "Code: " + errorCode
                                        + "\nError: " + errorName
                                        + "\nMessage: " + statusMessage;

                        Log.e(
                                "NearbyPlaces",
                                errorDetails,
                                apiException
                        );

                    } else {

                        Log.e(
                                "NearbyPlaces",
                                "Nearby search failed",
                                exception
                        );
                    }

                    Toast.makeText(
                            MapsActivity.this,
                            "Store search failed: " + errorDetails,
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            boolean granted = false;

            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                    break;
                }
            }

            if (granted) {
                enableUserLocation();
            } else {
                Toast.makeText(
                        this,
                        "Location permission is required to find nearby stores.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
