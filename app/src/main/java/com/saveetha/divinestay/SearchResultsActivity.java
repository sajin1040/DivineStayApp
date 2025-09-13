package com.saveetha.divinestay;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class SearchResultsActivity extends AppCompatActivity {

    private static final String TAG = "SearchResultsActivity";

    private RecyclerView recyclerView;
    private SearchResultAdapter adapter;
    private ArrayList<SearchResultItem> resultList;
    private ProgressBar progressBar;

    private static final String BASE_URL = Constants.BASE_URL + "search.php?query=";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("SearchResultsActivity", "onCreate called");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        recyclerView = findViewById(R.id.recyclerSearchResults);
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView reference is null. Check your layout XML for ID mismatch.");
            return; // prevent further crashes
        }
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        resultList = new ArrayList<>();
        adapter = new SearchResultAdapter(this, resultList);
        recyclerView.setAdapter(adapter);

        String query = getIntent().getStringExtra("query");
        Log.d("SearchResultsActivity", "Search query received: " + query);

        fetchSearchResults(query != null ? query : "");
    }


    private void fetchSearchResults(String query) {
        try {
            // Encode query to handle spaces/special chars
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
            String url = BASE_URL + encodedQuery;

            Log.d("SearchResultsActivity", "fetchSearchResults started with query: " + query);
            Log.d(TAG, "Fetching search results for query: " + query);
            Log.d(TAG, "GET URL: " + url);

            runOnUiThread(() -> progressBar.setVisibility(View.VISIBLE));

            RequestQueue queue = Volley.newRequestQueue(this);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                    response -> {
                        progressBar.setVisibility(View.GONE);
                        try {
                            String status = response.getString("status");
                            if ("success".equals(status)) {
                                JSONArray results = response.getJSONArray("results");
                                Log.d(TAG, "Received " + results.length() + " search results");
                                resultList.clear();

                                for (int i = 0; i < results.length(); i++) {
                                    JSONObject obj = results.getJSONObject(i);
                                    String name = obj.optString("name", "N/A").trim();
                                    String location = obj.optString("location", "N/A").replace("\n", " ").trim();
                                    String imageUrl = obj.optString("image_url", "").trim();

                                    Log.d(TAG, "Result " + i + ": " + name + ", Location: " + location);
                                    resultList.add(new SearchResultItem(name, location, imageUrl));
                                }


                                // Force update on UI thread
                                runOnUiThread(() -> adapter.notifyDataSetChanged());

                                if (resultList.isEmpty()) {
                                    Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing search results", e);
                            Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        progressBar.setVisibility(View.GONE);
                        Log.e(TAG, "Network error", error);
                        Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                    }
            );

            queue.add(request);
        } catch (Exception e) {
            Log.e(TAG, "Error encoding search query", e);
            Toast.makeText(this, "Invalid search query", Toast.LENGTH_SHORT).show();
        }
    }
}
