package com.saveetha.divinestay;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BookingDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ImageView backIcon, hotelImage;
    private TextView textHotelName, textRating, textHotelLocation, textHotelPrice,
            textDates, textGuests, textRoomType, textPhone, openMapText;
    private Button cancelBookingButton;
    private MapView mapView;
    private BottomNavigationView bottomNavigationView;

    private String bookingId, totalPrice;
    private double latitude = 0, longitude = 0;
    private static final String MAPVIEW_BUNDLE_KEY = "MapViewBundleKey";

    /** ✅ Fixed hotel-owner phone number */
    private static final String OWNER_PHONE = "9876543210";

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
        cancelBookingButton = findViewById(R.id.cancelBookingButton); // reused as cancel button
        mapView = findViewById(R.id.mapView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        backIcon.setOnClickListener(v -> finish());

        // ===== Get data safely from Intent =====
        Intent i = getIntent();
        bookingId  = i.getStringExtra("booking_id");
        String hotelName = i.getStringExtra("hotel_name");
        String rating    = i.getStringExtra("rating");
        String location  = i.getStringExtra("location");
        totalPrice       = i.getStringExtra("total_price");
        String imageUrl  = i.getStringExtra("hotel_image");
        String checkin   = i.getStringExtra("checkin_date");
        String checkout  = i.getStringExtra("checkout_date");
        String guests    = i.getStringExtra("guests");

        // ✅ Defaults to avoid nulls
        String roomType  = i.getStringExtra("room_type");
        if (roomType == null || roomType.isEmpty()) roomType = "Standard";

        String phone     = i.getStringExtra("phone");
        if (phone == null || phone.isEmpty()) phone = OWNER_PHONE;

        latitude  = i.getDoubleExtra("latitude", 0);
        longitude = i.getDoubleExtra("longitude", 0);

        // ===== Populate UI =====
        textHotelName.setText(hotelName != null ? hotelName : "");
        textRating.setText(rating != null ? rating : "");
        textHotelLocation.setText(location != null ? location : "");
        textHotelPrice.setText(totalPrice != null ? "₹" + totalPrice : "₹0");
        textDates.setText((checkin != null ? checkin : "") + " - " + (checkout != null ? checkout : ""));
        textGuests.setText(guests != null ? guests : "");
        textRoomType.setText(roomType);
        textPhone.setText(phone);   // ✅ always shows 9876543210 if missing

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).into(hotelImage);
        } else {
            hotelImage.setImageResource(R.drawable.placeholder_image);
        }

        // ===== MapView setup =====
        Bundle mapViewBundle = savedInstanceState != null
                ? savedInstanceState.getBundle(MAPVIEW_BUNDLE_KEY) : null;
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        openMapText.setOnClickListener(v -> openInGoogleMaps());
        setupBottomNavigation();

        cancelBookingButton.setOnClickListener(v -> cancelBooking());
    }

    private void cancelBooking() {
        if (bookingId == null || bookingId.isEmpty()) return;

        String url = Constants.BASE_URL + "cancel_booking.php?booking_id=" + bookingId;
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(BookingDetailsActivity.this,
                                "Failed to cancel booking", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    runOnUiThread(() -> {
                        Toast.makeText(BookingDetailsActivity.this,
                                "Booking cancelled successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(BookingDetailsActivity.this, MyBookingsActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    });
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(BookingDetailsActivity.this,
                                    "Failed to cancel booking", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (latitude != 0 && longitude != 0) {
            LatLng hotelLatLng = new LatLng(latitude, longitude);
            googleMap.addMarker(new MarkerOptions().position(hotelLatLng)
                    .title(textHotelName.getText().toString()));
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
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavouritesActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_bookings) {
                return true;
            } else if (id == R.id.nav_profile) {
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
