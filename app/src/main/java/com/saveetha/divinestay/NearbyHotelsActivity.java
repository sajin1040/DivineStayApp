package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.saveetha.divinestay.adapters.NearbyHotelsAdapter;
import com.saveetha.divinestay.models.HotelModel;
import com.saveetha.divinestay.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class NearbyHotelsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NearbyHotelsAdapter adapter;
    private ArrayList<HotelModel> hotelList;
    private ProgressBar progressBar;
    private ImageButton backIcon;
    private BottomNavigationView bottomNavigationView;

    private static final String HOTELS_URL = Constants.BASE_URL + "get_nearby_hotels.php";
    private static final String ADD_FAV_URL = Constants.BASE_URL + "add_favorite.php";
    private static final String REMOVE_FAV_URL = Constants.BASE_URL + "remove_favorite.php";

    private SessionManager sessionManager;
    private String userId = "";

    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby_hotels);

        initViews();

        sessionManager = SessionManager.getInstance(this);
        userId = sessionManager.getUserId();
        Log.d("NearbyHotelsActivity", "UserId from SessionManager: " + userId);

        requestQueue = Volley.newRequestQueue(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        hotelList = new ArrayList<>();

        adapter = new NearbyHotelsAdapter(this, hotelList, (position, model) -> {
            if (model.isFavourite()) {
                toggleFavorite(model.getId(), position, false);
            } else {
                toggleFavorite(model.getId(), position, true);
            }
        });

        recyclerView.setAdapter(adapter);

        backIcon.setOnClickListener(v -> finish());

        fetchNearbyHotels();

        setupBottomNavigation();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewHotels);
        backIcon = findViewById(R.id.backIcon);
        progressBar = findViewById(R.id.progressBar);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
    }

    private void fetchNearbyHotels() {
        progressBar.setVisibility(View.VISIBLE);
        hotelList.clear();

        String placeId = getIntent().getStringExtra("place_id");
        Log.d("NearbyHotelsActivity", "Received place_id: " + placeId);

        String userId = sessionManager.getUserId();

        if (placeId == null || placeId.isEmpty()) {
            Toast.makeText(this, "Place ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String url = HOTELS_URL + "?place_id=" + placeId;
        if (userId != null && !userId.trim().isEmpty()) {
            url += "&user_id=" + userId;
        }
        Log.d("NearbyHotelsActivity", "Fetching hotels from URL: " + url);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        Log.d("NearbyHotelsResponse", response);
                        if (response.trim().startsWith("{")) {
                            JSONObject obj = new JSONObject(response);
                            if (obj.has("error")) {
                                Toast.makeText(this, obj.getString("error"), Toast.LENGTH_LONG).show();
                                return;
                            }
                        }
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            HotelModel hotel = new HotelModel(
                                    obj.getString("id"),
                                    obj.getString("name"),
                                    obj.getString("location"),
                                    obj.getString("image_url"),
                                    obj.getString("price"),
                                    obj.optString("description", null),
                                    obj.optString("facilities", null),
                                    null,  // contact null for now
                                    obj.getBoolean("is_favorite"),
                                    obj.optString("rating", null),
                                    obj.optString("distance", null),
                                    obj.optString("duration", null)
                            );
                            hotelList.add(hotel);
                        }

                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void toggleFavorite(String hotelId, int position, boolean add) {
        String url = add ? ADD_FAV_URL : REMOVE_FAV_URL;
        url += "?user_id=" + userId + "&hotel_id=" + hotelId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    hotelList.get(position).setFavourite(add);
                    adapter.notifyItemChanged(position);
                    Toast.makeText(this, add ? "Added to favourites" : "Removed from favourites", Toast.LENGTH_SHORT).show();
                },
                error -> Toast.makeText(this, "Error updating favourite", Toast.LENGTH_SHORT).show());

        requestQueue.add(request);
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
