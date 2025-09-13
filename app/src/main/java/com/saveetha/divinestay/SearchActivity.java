package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SearchActivity extends AppCompatActivity {

    private EditText editSearch;
    private ImageView searchIcon, backIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize Views
        editSearch = findViewById(R.id.editSearch);
        searchIcon = findViewById(R.id.searchIcon);
        backIcon = findViewById(R.id.backIcon);

        // Search click
        searchIcon.setOnClickListener(v -> {
            String query = editSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                Intent intent = new Intent(SearchActivity.this, SearchResultsActivity.class);
                intent.putExtra("query", query);
                startActivity(intent);
            } else {
                Toast.makeText(SearchActivity.this, "Enter a keyword to search", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button
        backIcon.setOnClickListener(v -> finish());


    }
}
