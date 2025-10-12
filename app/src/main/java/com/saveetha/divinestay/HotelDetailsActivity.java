package com.saveetha.divinestay;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

public class HotelDetailsActivity extends AppCompatActivity {

    private ImageView imageStay, backIcon;
    private TextView textHotelName, textHotelLocation, textRating, textPrice, textDescription, openMapText;
    private LinearLayout facilitiesList;
    private Button btnBooking;
    private ProgressBar progressBar;
    private MapView mapView;

    private double lat = 0, lng = 0;
    private String hotelName = "";
    private String hotelLocation = "";
    private String hotelRating = "";
    private String imageUrl = "";
    private int pricePerNightVal = 0; // store as integer for calculation

    private static final String MAPVIEW_BUNDLE_KEY = "MapViewBundleKey";
    private String hotelId;
    private static final String BASE_URL = Constants.BASE_URL + "get_hotel_details.php";
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_details);

        imageStay = findViewById(R.id.imageStay);
        backIcon = findViewById(R.id.backIcon);
        textHotelName = findViewById(R.id.textHotelName);
        textHotelLocation = findViewById(R.id.textHotelLocation);
        textRating = findViewById(R.id.textRating);
        textPrice = findViewById(R.id.textPrice);
        textDescription = findViewById(R.id.textDescription);
        facilitiesList = findViewById(R.id.facilitiesList);
        btnBooking = findViewById(R.id.btnBooking);
        progressBar = findViewById(R.id.progressBar);
        mapView = findViewById(R.id.mapView);
        openMapText = findViewById(R.id.openMapText);

        requestQueue = Volley.newRequestQueue(this);

        // MapView setup
        Bundle mapViewBundle = null;
        if (savedInstanceState != null) {
            mapViewBundle = savedInstanceState.getBundle(MAPVIEW_BUNDLE_KEY);
        }
        mapView.onCreate(mapViewBundle);

        // Get hotel ID from intent
        hotelId = getIntent().getStringExtra("hotel_id");
        if (hotelId == null || hotelId.isEmpty()) {
            Toast.makeText(this, "Hotel ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        backIcon.setOnClickListener(v -> onBackPressed());

        fetchHotelDetails();

        btnBooking.setOnClickListener(v -> {
            Intent intent = new Intent(HotelDetailsActivity.this, BookingActivity.class);
            intent.putExtra("hotel_id", hotelId);
            intent.putExtra("hotel_name", hotelName);
            intent.putExtra("hotel_location", hotelLocation);
            intent.putExtra("hotel_rating", hotelRating);
            intent.putExtra("hotel_price", pricePerNightVal);
            intent.putExtra("hotel_image", imageUrl);
            intent.putExtra("latitude", lat);
            intent.putExtra("longitude", lng);
            startActivity(intent);
        });
    }

    private void fetchHotelDetails() {
        progressBar.setVisibility(View.VISIBLE);

        String url = BASE_URL + "?id=" + hotelId;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        JSONObject obj = new JSONObject(response);

                        hotelId = obj.optString("id", "");
                        hotelName = obj.optString("name", "N/A");
                        hotelLocation = obj.optString("location", "N/A");
                        hotelRating = obj.optString("rating", "N/A");
                        pricePerNightVal = obj.optInt("price", 0);

                        textHotelName.setText(hotelName);
                        textHotelLocation.setText(hotelLocation);
                        textRating.setText(hotelRating);
                        textPrice.setText("₹" + pricePerNightVal);
                        textDescription.setText(obj.optString("description", "No description available"));

                        imageUrl = obj.optString("image_url", "");
                        if (!imageUrl.isEmpty()) {
                            Picasso.get()
                                    .load(imageUrl)
                                    .placeholder(R.drawable.placeholder_image)
                                    .error(R.drawable.error_image)
                                    .into(imageStay);

                            // Click to open fullscreen
                            imageStay.setOnClickListener(v -> {
                                Intent intent = new Intent(HotelDetailsActivity.this, FullScreenImageActivity.class);
                                intent.putExtra("image_url", imageUrl);
                                startActivity(intent);
                            });

                        } else {
                            imageStay.setImageResource(R.drawable.placeholder_image);
                        }

                        // Populate facilities
                        String facilities = obj.optString("facilities", "");
                        facilitiesList.removeAllViews();
                        if (!facilities.isEmpty()) {
                            String[] items = facilities.split(",");
                            for (String item : items) {
                                TextView facility = new TextView(HotelDetailsActivity.this);
                                facility.setText("• " + item.trim());
                                facility.setTextSize(14);
                                facility.setTextColor(ContextCompat.getColor(this, R.color.dark_gray));
                                facility.setPadding(0, 0, 20, 10);
                                facilitiesList.addView(facility);
                            }
                        }

                        // Parse coordinates for map
                        lat = obj.optDouble("latitude", 0);
                        lng = obj.optDouble("longitude", 0);
                        setUpMap();

                        openMapText.setOnClickListener(v -> {
                            String uri = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(" + hotelName + ")";
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                            intent.setPackage("com.google.android.apps.maps");
                            startActivity(intent);
                        });

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Invalid data received", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load hotel details", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void setUpMap() {
        mapView.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(GoogleMap googleMap) {
                if (lat != 0 && lng != 0) {
                    LatLng hotelLocationLatLng = new LatLng(lat, lng);
                    googleMap.addMarker(new MarkerOptions().position(hotelLocationLatLng).title(hotelName));
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(hotelLocationLatLng, 15f));
                    googleMap.getUiSettings().setAllGesturesEnabled(false);
                    mapView.setOnClickListener(v -> {
                        String uri = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(" + hotelName + ")";
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                        intent.setPackage("com.google.android.apps.maps");
                        startActivity(intent);
                    });
                }
            }
        });
    }

    // MapView lifecycle methods
    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onStart() { super.onStart(); mapView.onStart(); }
    @Override protected void onStop() { super.onStop(); mapView.onStop(); }
    @Override protected void onPause() { mapView.onPause(); super.onPause(); }
    @Override protected void onDestroy() { mapView.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle mapViewBundle = outState.getBundle(MAPVIEW_BUNDLE_KEY);
        if (mapViewBundle == null) {
            mapViewBundle = new Bundle();
            outState.putBundle(MAPVIEW_BUNDLE_KEY, mapViewBundle);
        }
        mapView.onSaveInstanceState(mapViewBundle);
    }
}
