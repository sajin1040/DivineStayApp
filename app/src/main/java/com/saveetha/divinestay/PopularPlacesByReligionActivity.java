package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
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

public class PopularPlacesByReligionActivity extends AppCompatActivity {

    private RecyclerView placesRecyclerView;
    private PlaceAdapter placeAdapter;
    private final List<PlaceModel> placeList = new ArrayList<>();
    private TextView headingText;
    private BottomNavigationView bottomNavigationView;

    private static final String BASE_URL = Constants.BASE_URL;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_popular_places_by_religion);

        placesRecyclerView = findViewById(R.id.placesRecyclerView);
        headingText = findViewById(R.id.religionTitle);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        placesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        placeAdapter = new PlaceAdapter(this, placeList, place -> {
            Intent intent = new Intent(PopularPlacesByReligionActivity.this, NearbyHotelsActivity.class);
            intent.putExtra("place_id", place.getId());
            startActivity(intent);
            Log.d("PopularPlaces", "Clicked place_id: " + place.getId());

        });

        placesRecyclerView.setAdapter(placeAdapter);

        // Get both religionId and religionName from intent extras
        String religionId = getIntent().getStringExtra("religionId");
        String religionName = getIntent().getStringExtra("religionName");

        if (religionId == null || religionId.isEmpty()) {
            Toast.makeText(this, "Religion not specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (religionName != null && !religionName.isEmpty()) {
            headingText.setText("Showing results for " + religionName);
        } else {
            headingText.setText("Showing results");
        }

        loadPlacesByReligionId(religionId);
        setupBottomNavigation();
    }

    private void loadPlacesByReligionId(String religionId) {
        String url = BASE_URL + "get_places_by_religion.php?religion_id=" + religionId;
        Log.d("PopularPlacesByReligion", "Fetching places from URL: " + url);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    placeList.clear();
                    Log.d("PopularPlacesByReligion", "Response length: " + response.length());
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);

                            String id = obj.getString("id");
                            String relId = obj.getString("religion_id");
                            String name = obj.getString("place_name");
                            String state = obj.getString("state");
                            String imageUrl = obj.getString("image_url");

                            placeList.add(new PlaceModel(id, relId, name, state, imageUrl));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    Log.d("PopularPlacesByReligion", "Places loaded: " + placeList.size());
                    placeAdapter.notifyDataSetChanged();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load places", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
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
}
