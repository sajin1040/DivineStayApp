package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView religionSliderRecyclerView, popularDestinationsRecyclerView;
    private BottomNavigationView bottomNavigationView;
    private ImageView notificationIcon;
    private View redDot;
    // Removed showAllText since "Show all" is removed from layout

    private boolean hasNewNotification = true;

    private final String BASE_URL = Constants.BASE_URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();

        fetchReligionCards();
        fetchPopularDestinations();

        setupTopBarClicks();
        setupBottomNavigation();
        checkNotificationStatus();
    }

    private void initViews() {
        religionSliderRecyclerView = findViewById(R.id.religionSliderRecyclerView);
        popularDestinationsRecyclerView = findViewById(R.id.popularDestinationsRecyclerView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        notificationIcon = findViewById(R.id.ic_notification);
        redDot = findViewById(R.id.redDot);
        // Removed showAllText initialization
    }

    private void fetchReligionCards() {
        religionSliderRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        String url = BASE_URL + "get_religions.php";

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    List<ReligionCard> religions = new ArrayList<>();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            int id = obj.getInt("id");
                            String name = obj.getString("name");
                            String imageUrl = obj.getString("image");

                            religions.add(new ReligionCard(id, name, imageUrl));
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing religions data", Toast.LENGTH_SHORT).show();
                    }

                    ReligionCardAdapter adapter = new ReligionCardAdapter(this, religions, religion -> {
                        Intent intent = new Intent(HomeActivity.this, PopularPlacesByReligionActivity.class);
                        intent.putExtra("religionId", String.valueOf(religion.getReligionId()));
                        intent.putExtra("religionName", religion.getReligionName());
                        startActivity(intent);
                    });

                    religionSliderRecyclerView.setAdapter(adapter);
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load religions", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void fetchPopularDestinations() {
        popularDestinationsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        String url = BASE_URL + "get_popular_destinations.php";

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    List<PopularDestination> destinations = new ArrayList<>();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            String placeId = obj.optString("id", "");
                            String title = obj.optString("title", "No title");
                            String location = obj.optString("location", "Unknown");
                            String imageUrl = obj.optString("image_url", "");

                            destinations.add(new PopularDestination(placeId, title, location, imageUrl));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing destinations data", Toast.LENGTH_SHORT).show();
                    }

                    PopularDestinationAdapter adapter = new PopularDestinationAdapter(
                            this,
                            destinations,
                            destination -> {
                                Intent intent = new Intent(HomeActivity.this, NearbyHotelsActivity.class);
                                intent.putExtra("place_id", destination.getPlaceId());
                                startActivity(intent);
                            }
                    );
                    popularDestinationsRecyclerView.setAdapter(adapter);
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load destinations", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void setupTopBarClicks() {
        notificationIcon.setOnClickListener(v -> {
            hasNewNotification = false;
            redDot.setVisibility(View.GONE);
            startActivity(new Intent(HomeActivity.this, NotificationActivity.class));
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavouritesActivity.class));
                return true;
            } else if (id == R.id.nav_bookings) {
                startActivity(new Intent(this, MyBookingsActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }

            return false;
        });
    }

    private void checkNotificationStatus() {
        redDot.setVisibility(hasNewNotification ? View.VISIBLE : View.GONE);
    }

}
