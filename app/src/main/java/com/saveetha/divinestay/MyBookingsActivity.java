package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.saveetha.divinestay.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MyBookingsActivity extends AppCompatActivity {

    private ImageView backIcon;
    private BottomNavigationView bottomNavigationView;

    private RecyclerView recyclerView;
    private BookingAdapter bookingAdapter;
    private List<BookingModel> bookingList = new ArrayList<>();
    private SessionManager sessionManager;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        sessionManager = SessionManager.getInstance(this);
        userId = sessionManager.getUserId();

        backIcon = findViewById(R.id.backIcon);
        recyclerView = findViewById(R.id.recyclerBookings);
        bottomNavigationView = findViewById(R.id.bottomNavigationView); // ✅ Initialize

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(bookingList, booking -> {
            // Click → open BookingDetailsActivity
            Intent intent = new Intent(MyBookingsActivity.this, BookingDetailsActivity.class);
            intent.putExtra("booking_id", booking.getBookingId());
            intent.putExtra("hotel_name", booking.getHotelName());
            intent.putExtra("hotel_image", booking.getImageUrl());
            intent.putExtra("location", booking.getLocation());
            intent.putExtra("rating", booking.getRating());
            intent.putExtra("price", booking.getPricePerNight());
            intent.putExtra("checkin_date", booking.getCheckinDate());
            intent.putExtra("checkout_date", booking.getCheckoutDate());
            intent.putExtra("guests", booking.getGuests());
            intent.putExtra("latitude", booking.getLatitude());
            intent.putExtra("longitude", booking.getLongitude());
            startActivity(intent);
        });
        recyclerView.setAdapter(bookingAdapter);

        backIcon.setOnClickListener(v -> finish());

        setupBottomNavigation(); // ✅ Activate bottom navigation
        fetchUserBookings();
    }

    private void fetchUserBookings() {
        String url = Constants.BASE_URL + "get_user_bookings.php?user_id=" + userId;
        Log.d("MyBookingsActivity", "Fetching from: " + url);

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(MyBookingsActivity.this, "Failed to load bookings", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String resStr = response.body().string();
                        JSONArray jsonArray = new JSONArray(resStr);
                        bookingList.clear();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            BookingModel booking = new BookingModel(
                                    obj.getString("booking_id"),
                                    obj.getString("hotel_name"),
                                    obj.getString("location"),
                                    obj.getString("rating"),
                                    obj.getString("price_per_night"),
                                    obj.getString("image_url"),
                                    obj.getString("checkin_date"),
                                    obj.getString("checkout_date"),
                                    obj.getString("guests"),
                                    obj.optDouble("latitude", 0),
                                    obj.optDouble("longitude", 0)
                            );
                            bookingList.add(booking);
                        }

                        runOnUiThread(() -> bookingAdapter.notifyDataSetChanged());

                    } catch (Exception e) {
                        runOnUiThread(() ->
                                Toast.makeText(MyBookingsActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show());
                    }
                }
            }
        });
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
                return true; // Already here
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
