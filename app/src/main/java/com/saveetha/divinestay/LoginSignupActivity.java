package com.saveetha.divinestay;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

public class LoginSignupActivity extends AppCompatActivity {

    private TextView tabLogin, tabSignup;
    private ViewPager2 viewPager;
    private LoginSignupAdapter pagerAdapter;

    // Cached colors
    private int selectedColor;
    private int unselectedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_signup);

        // Initialize colors from resources
        selectedColor = ContextCompat.getColor(this, R.color.tab_selected_text);
        unselectedColor = ContextCompat.getColor(this, R.color.tab_unselected_text);

        tabLogin = findViewById(R.id.tab_login);
        tabSignup = findViewById(R.id.tab_signup);
        viewPager = findViewById(R.id.viewPager);

        // Set up adapter for ViewPager
        pagerAdapter = new LoginSignupAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Restore last selected tab if available
        int startTab = 0; // Default to Login tab
        if (savedInstanceState != null) {
            startTab = savedInstanceState.getInt("selectedTab", 0);
        }
        viewPager.setCurrentItem(startTab, false);
        updateTabs(startTab == 0);

        // Handle swipe page changes
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateTabs(position == 0);
            }
        });

        // Tab click listeners
        tabLogin.setOnClickListener(v -> viewPager.setCurrentItem(0));
        tabSignup.setOnClickListener(v -> viewPager.setCurrentItem(1));
    }

    private void updateTabs(boolean isLoginSelected) {
        tabLogin.setBackgroundResource(isLoginSelected ? R.drawable.tab_selected : android.R.color.transparent);
        tabSignup.setBackgroundResource(!isLoginSelected ? R.drawable.tab_selected : android.R.color.transparent);

        tabLogin.setTextColor(isLoginSelected ? selectedColor : unselectedColor);
        tabSignup.setTextColor(!isLoginSelected ? selectedColor : unselectedColor);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selectedTab", viewPager.getCurrentItem());
    }
}
