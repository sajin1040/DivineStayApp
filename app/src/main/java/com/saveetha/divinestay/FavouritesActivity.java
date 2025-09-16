package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.saveetha.divinestay.adapters.NearbyHotelsAdapter;
import com.saveetha.divinestay.models.HotelModel;
import com.saveetha.divinestay.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class FavouritesActivity extends AppCompatActivity {

    private RecyclerView recyclerFavourites;
    private ArrayList<HotelModel> hotelList;
    private NearbyHotelsAdapter adapter;
    private SessionManager sessionManager;
    private ImageView backIcon;

    private RequestQueue requestQueue;

    // API endpoints for toggle favorite
    private static final String ADD_FAV_URL = Constants.BASE_URL + "add_favorite.php";
    private static final String REMOVE_FAV_URL = Constants.BASE_URL + "remove_favorite.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);

        sessionManager = SessionManager.getInstance(this);
        requestQueue = Volley.newRequestQueue(this);

        initViews();

        hotelList = new ArrayList<>();

        // Pass a listener to handle favorite toggle
        adapter = new NearbyHotelsAdapter(this, hotelList, (position, hotel) -> {
            toggleFavorite(hotel.getId(), position, !hotel.isFavourite());
        }, false);  // false = show fav button

        recyclerFavourites.setLayoutManager(new LinearLayoutManager(this));
        recyclerFavourites.setAdapter(adapter);

        backIcon.setOnClickListener(v -> finish());

        fetchFavorites();

        setupBottomNavigation();
    }

    private void initViews() {
        recyclerFavourites = findViewById(R.id.recyclerFavourites);
        backIcon = findViewById(R.id.backIcon);
    }

    private void fetchFavorites() {
        String userId = sessionManager.getUserId();
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String url = Constants.BASE_URL + "get_favorites.php?user_id=" + userId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        Log.d("FavouritesActivity", "Response: " + response);

                        JSONArray array = new JSONArray(response);
                        hotelList.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            HotelModel hotel = new HotelModel(
                                    obj.getString("id"),
                                    obj.getString("name"),
                                    obj.getString("location"),
                                    obj.getString("image_url"),
                                    obj.getString("price"),
                                    obj.optString("description", ""),
                                    obj.optString("facilities", ""),
                                    obj.optString("contact", ""),
                                    true,                // isFavourite
                                    obj.optString("rating", null),     // may be null
                                    obj.optString("distance", null),   // may be null
                                    obj.optString("duration", null)    // may be null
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
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void toggleFavorite(String hotelId, int position, boolean add) {
        String userId = sessionManager.getUserId();
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = add ? ADD_FAV_URL : REMOVE_FAV_URL;
        url += "?user_id=" + userId + "&hotel_id=" + hotelId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.has("success") && obj.getBoolean("success")) {
                            // Update local list and UI
                            hotelList.get(position).setFavourite(add);

                            if (!add) {
                                // If removed from favorites, remove item from list and update UI
                                hotelList.remove(position);
                                adapter.notifyItemRemoved(position);
                            } else {
                                adapter.notifyItemChanged(position);
                            }

                            Toast.makeText(this, add ? "Added to favourites" : "Removed from favourites", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, obj.optString("error", "Operation failed"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Invalid server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error updating favourite", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_favorites);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            } else if (id == R.id.nav_favorites) {
                // Already here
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
