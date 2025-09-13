package com.saveetha.divinestay;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BookingDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ImageView backIcon, hotelImage;
    private TextView textHotelName, textRating, textHotelLocation, textHotelPrice,
            textDates, textGuests, textRoomType, textPhone, openMapText;
    private MapView mapView;
    private BottomNavigationView bottomNavigationView;

    private double latitude = 0, longitude = 0;
    private static final String MAPVIEW_BUNDLE_KEY = "MapViewBundleKey";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        // Bind views
        backIcon = findViewById(R.id.backIcon);
        hotelImage = findViewById(R.id.hotelImage);
        textHotelName = findViewById(R.id.textHotelName);
        textRating = findViewById(R.id.textRating);
        textHotelLocation = findViewById(R.id.textHotelLocation);
        textHotelPrice = findViewById(R.id.textHotelPrice);
        textDates = findViewById(R.id.textDates);
        textGuests = findViewById(R.id.textGuests);
        textRoomType = findViewById(R.id.textRoomType);
        textPhone = findViewById(R.id.textPhone);
        openMapText = findViewById(R.id.openMapText);
        mapView = findViewById(R.id.mapView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        backIcon.setOnClickListener(v -> finish());

        // Get data from Intent
        Intent i = getIntent();
        String hotelName = i.getStringExtra("hotel_name");
        String rating = i.getStringExtra("rating");
        String location = i.getStringExtra("location");
        String price = i.getStringExtra("price");
        String imageUrl = i.getStringExtra("hotel_image");
        String checkin = i.getStringExtra("checkin_date");
        String checkout = i.getStringExtra("checkout_date");
        String guests = i.getStringExtra("guests");
        String roomType = i.getStringExtra("room_type");
        String phone = i.getStringExtra("phone");
        latitude = i.getDoubleExtra("latitude", 0);
        longitude = i.getDoubleExtra("longitude", 0);
        Log.d("BookingDetailsActivity", "Latitude: " + latitude + ", Longitude: " + longitude);

        // Populate UI
        textHotelName.setText(hotelName);
        textRating.setText(rating);
        textHotelLocation.setText(location);
        textHotelPrice.setText("₹" + price + " /night");
        textDates.setText(checkin + " - " + checkout);
        textGuests.setText(guests);
        textRoomType.setText(roomType);
        textPhone.setText(phone);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).into(hotelImage);
        } else {
            hotelImage.setImageResource(R.drawable.placeholder_image);
        }

        // MapView setup
        Bundle mapViewBundle = null;
        if (savedInstanceState != null) {
            mapViewBundle = savedInstanceState.getBundle(MAPVIEW_BUNDLE_KEY);
        }
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        // Open in Google Maps
        openMapText.setOnClickListener(v -> openInGoogleMaps());

        // Setup bottom navigation
        setupBottomNavigation();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (latitude != 0 && longitude != 0) {
            LatLng hotelLatLng = new LatLng(latitude, longitude);
            googleMap.addMarker(new MarkerOptions().position(hotelLatLng).title(textHotelName.getText().toString()));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(hotelLatLng, 15f));
            googleMap.getUiSettings().setAllGesturesEnabled(false);
            mapView.setOnClickListener(v -> openInGoogleMaps());
        }
    }

    private void openInGoogleMaps() {
        String uri = "geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude
                + "(" + textHotelName.getText().toString() + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_bookings);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (item.getItemId() == R.id.nav_favorites) {
                startActivity(new Intent(this, FavouritesActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (item.getItemId() == R.id.nav_bookings) {
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    // MapView lifecycle
    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onStart() { super.onStart(); mapView.onStart(); }
    @Override protected void onStop() { super.onStop(); mapView.onStop(); }
    @Override protected void onPause() { mapView.onPause(); super.onPause(); }
    @Override protected void onDestroy() { mapView.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle mapViewBundle = outState.getBundle(MAPVIEW_BUNDLE_KEY);
        if (mapViewBundle == null) {
            mapViewBundle = new Bundle();
            outState.putBundle(MAPVIEW_BUNDLE_KEY, mapViewBundle);
        }
        mapView.onSaveInstanceState(mapViewBundle);
    }
}
