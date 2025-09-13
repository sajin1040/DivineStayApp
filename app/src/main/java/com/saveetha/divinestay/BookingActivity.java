package com.saveetha.divinestay;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.saveetha.divinestay.utils.SessionManager;
import com.saveetha.divinestay.utils.UserManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {

    private TextView textCheckInDate, textCheckOutDate;
    private TextView textAdultCount, textChildrenCount;
    private TextView textNights, textCleaningFee, textServiceFee, textTotalPayment;

    private Calendar checkInCalendar, checkOutCalendar;
    private int adultCount = 1;
    private int childrenCount = 0;

    private String hotelId;
    private int pricePerNight;
    private String hotelName, hotelLocation, hotelRating;
    private String userEmail;


    private static final int CLEANING_FEE = 199;
    private static final int SERVICE_FEE = 199;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // UI elements
        textCheckInDate = findViewById(R.id.textCheckInDate);
        textCheckOutDate = findViewById(R.id.textCheckOutDate);
        textAdultCount = findViewById(R.id.textAdultCount);
        textChildrenCount = findViewById(R.id.textChildrenCount);
        textNights = findViewById(R.id.textNights);
        textCleaningFee = findViewById(R.id.textCleaningFee);
        textServiceFee = findViewById(R.id.textServiceFee);
        textTotalPayment = findViewById(R.id.textTotalPayment);

        // Get user session
        userEmail = SessionManager.getInstance(this).getEmail();

        // Get data from intent
        hotelId = getIntent().getStringExtra("hotel_id");
        hotelName = getIntent().getStringExtra("hotel_name");
        hotelLocation = getIntent().getStringExtra("hotel_location");
        hotelRating = getIntent().getStringExtra("hotel_rating");
        pricePerNight = getIntent().getIntExtra("hotel_price", 0);

        // Listeners for dates
        findViewById(R.id.checkInLayout).setOnClickListener(v -> openDatePicker(true));
        findViewById(R.id.checkOutLayout).setOnClickListener(v -> openDatePicker(false));

        // Guest count listeners
        findViewById(R.id.btnAddAdult).setOnClickListener(v -> updateCount(true, 1));
        findViewById(R.id.btnMinusAdult).setOnClickListener(v -> updateCount(true, -1));
        findViewById(R.id.btnAddChildren).setOnClickListener(v -> updateCount(false, 1));
        findViewById(R.id.btnMinusChildren).setOnClickListener(v -> updateCount(false, -1));

        // Payment method edit
        findViewById(R.id.btnEditCard).setOnClickListener(v -> showCardEditDialog());

        // Confirm button → CheckoutActivity
        findViewById(R.id.confirmButton).setOnClickListener(v -> goToCheckout());
    }

    private void updateCount(boolean isAdult, int delta) {
        if (isAdult) {
            adultCount = Math.max(1, adultCount + delta);
            textAdultCount.setText(String.valueOf(adultCount));
        } else {
            childrenCount = Math.max(0, childrenCount + delta);
            textChildrenCount.setText(String.valueOf(childrenCount));
        }
    }

    private void openDatePicker(boolean isCheckIn) {
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

                    String formattedDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            .format(selected.getTime());

                    if (isCheckIn) {
                        checkInCalendar = selected;
                        textCheckInDate.setText(formattedDate);
                    } else {
                        checkOutCalendar = selected;
                        textCheckOutDate.setText(formattedDate);
                    }
                    updatePriceDetails();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void updatePriceDetails() {
        if (checkInCalendar != null && checkOutCalendar != null) {
            long diffMillis = checkOutCalendar.getTimeInMillis() - checkInCalendar.getTimeInMillis();
            int nights = (int) TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (nights <= 0) {
                Toast.makeText(this, "Check-out must be after Check-in", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pricePerNight <= 0) {
                Toast.makeText(this, "Hotel price not available", Toast.LENGTH_SHORT).show();
                return;
            }

            int base = pricePerNight * nights;
            int total = base + CLEANING_FEE + SERVICE_FEE;

            textNights.setText("₹" + base + " (" + nights + " nights)");
            textCleaningFee.setText("₹" + CLEANING_FEE);
            textServiceFee.setText("₹" + SERVICE_FEE);
            textTotalPayment.setText("₹" + total);
        }
    }

    private void showCardEditDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Payment Method")
                .setMessage("Only Cash is supported in this version.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void goToCheckout() {
        if (checkInCalendar == null || checkOutCalendar == null) {
            Toast.makeText(this, "Please select check-in and check-out dates", Toast.LENGTH_SHORT).show();
            return;
        }

        int nights = (int) TimeUnit.MILLISECONDS.toDays(
                checkOutCalendar.getTimeInMillis() - checkInCalendar.getTimeInMillis()
        );
        if (nights <= 0) {
            Toast.makeText(this, "Invalid date selection", Toast.LENGTH_SHORT).show();
            return;
        }

        int base = pricePerNight * nights;
        int total = base + CLEANING_FEE + SERVICE_FEE;

        // Inside your click/confirm handler before moving to CheckoutActivity
        Intent intent = new Intent(BookingActivity.this, CheckoutActivity.class);

// User & hotel info
        intent.putExtra("user_email", userEmail);
        intent.putExtra("hotel_id", hotelId);
        intent.putExtra("hotel_name", hotelName);
        intent.putExtra("hotel_location", hotelLocation);
        intent.putExtra("hotel_rating", hotelRating);

// Dates in API-safe format (yyyy-MM-dd)
        SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        intent.putExtra("check_in", apiFormat.format(checkInCalendar.getTime()));
        intent.putExtra("check_out", apiFormat.format(checkOutCalendar.getTime()));

// Guests & pricing
        intent.putExtra("adults", adultCount);
        intent.putExtra("children", childrenCount);
        intent.putExtra("nights", nights);
        intent.putExtra("price_per_night", pricePerNight);
        intent.putExtra("total_price", total);

// Hotel image
        String hotelImage = getIntent().getStringExtra("hotel_image");
        intent.putExtra("hotel_image", hotelImage);

// Room type (default "Standard" if missing)
        String roomType = getIntent().getStringExtra("room_type");
        if (roomType == null) roomType = "Standard";
        intent.putExtra("room_type", roomType);

// Phone number (fall back to current logged-in user's phone)
        String phone = getIntent().getStringExtra("phone");
        if (phone == null) phone = UserManager.getInstance().getPhone();
        intent.putExtra("phone", phone);

// Map coordinates for BookingDetailsActivity later
        double latitude = getIntent().getDoubleExtra("latitude", 0);
        double longitude = getIntent().getDoubleExtra("longitude", 0);
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);

// Launch CheckoutActivity
        startActivity(intent);

    }
}
