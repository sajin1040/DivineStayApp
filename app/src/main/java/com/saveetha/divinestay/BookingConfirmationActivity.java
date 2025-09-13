package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BookingConfirmationActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Handle Bottom Navigation clicks with stack clearing
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                goToActivity(HomeActivity.class);
                return true;
            } else if (id == R.id.nav_favorites) {
                goToActivity(FavouritesActivity.class);
                return true;
            } else if (id == R.id.nav_bookings) {
                goToActivity(MyBookingsActivity.class);
                return true;
            } else if (id == R.id.nav_profile) {
                goToActivity(ProfileActivity.class);
                return true;
            }
            return false;
        });

    }

    private void goToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(this, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Always go Home when back is pressed
        super.onBackPressed();
        goToActivity(HomeActivity.class);
    }
}
