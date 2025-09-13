package com.saveetha.divinestay;

import static com.saveetha.divinestay.Constants.BASE_URL;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.saveetha.divinestay.utils.SessionManager;
import com.saveetha.divinestay.utils.UserManager;
import com.squareup.picasso.Callback;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private ImageView hotelImage;
    private TextView hotelName, hotelRating, hotelLocation, hotelPrice;
    private TextView bookingDates, bookingGuest, bookingRoomType, bookingPhone;
    private TextView priceAmount, platformFee, totalPrice;
    private Button btnConfirmPay;

    private String hotelId, hotelNameStr, hotelLocationStr, hotelRatingStr, hotelImgUrl;
    private int pricePerNight, nights, guests, total, platformFeeInt = 199;
    private String checkIn, checkOut, userPhone, roomType;
    private int adults, children;
    private double latitude, longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Picasso.get().setLoggingEnabled(true);
        Picasso.get().setIndicatorsEnabled(true);

        // Bind views
        hotelImage     = findViewById(R.id.hotelImage);
        hotelName      = findViewById(R.id.hotelName);
        hotelRating    = findViewById(R.id.hotelRating);
        hotelLocation  = findViewById(R.id.hotelLocation);
        hotelPrice     = findViewById(R.id.hotelPrice);
        bookingDates   = findViewById(R.id.bookingDates);
        bookingGuest   = findViewById(R.id.bookingGuest);
        bookingRoomType= findViewById(R.id.bookingRoomType);
        bookingPhone   = findViewById(R.id.bookingPhone);
        priceAmount    = findViewById(R.id.priceAmount);
        platformFee    = findViewById(R.id.platformFee);
        totalPrice     = findViewById(R.id.totalPrice);
        btnConfirmPay  = findViewById(R.id.btnConfirmPay);

        // Get data from BookingActivity
        Intent intent = getIntent();
        hotelId         = intent.getStringExtra("hotel_id");
        hotelNameStr    = intent.getStringExtra("hotel_name");
        hotelLocationStr= intent.getStringExtra("hotel_location");
        hotelRatingStr  = intent.getStringExtra("hotel_rating");
        pricePerNight   = intent.getIntExtra("price_per_night", 0);
        checkIn         = intent.getStringExtra("check_in");
        checkOut        = intent.getStringExtra("check_out");
        adults          = intent.getIntExtra("adults", 1);
        children        = intent.getIntExtra("children", 0);
        nights          = intent.getIntExtra("nights", 1);
        total           = intent.getIntExtra("total_price", 0);
        hotelImgUrl     = intent.getStringExtra("hotel_image");

        // ✅ New: extras for room type, phone, lat/lng
        roomType        = intent.getStringExtra("room_type");
        if (roomType == null) roomType = "Standard";
        userPhone       = intent.getStringExtra("phone");
        if (userPhone == null) userPhone = UserManager.getInstance().getPhone();
        latitude        = intent.getDoubleExtra("latitude", 0);
        longitude       = intent.getDoubleExtra("longitude", 0);

        guests = adults + children;

        // Fill hotel details
        hotelName.setText(hotelNameStr != null ? hotelNameStr : "N/A");
        hotelLocation.setText(hotelLocationStr != null ? hotelLocationStr : "N/A");
        hotelRating.setText(hotelRatingStr != null ? hotelRatingStr : "N/A");
        hotelPrice.setText("₹" + pricePerNight + " /night");

        Log.d("CheckoutActivity", "Hotel Image URL: " + hotelImgUrl);
        Log.d("CheckoutActivity", "Latitude: " + latitude + ", Longitude: " + longitude);

        // Load hotel image
        if (hotelImgUrl != null && !hotelImgUrl.isEmpty()) {
            Picasso.get()
                    .load(hotelImgUrl)
                    .networkPolicy(NetworkPolicy.NO_CACHE, NetworkPolicy.NO_STORE)
                    .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .into(hotelImage, new Callback() {
                        @Override public void onSuccess() {}
                        @Override public void onError(Exception e) {
                            Log.e("Picasso", "Failed to load image", e);
                        }
                    });
        } else {
            hotelImage.setImageResource(R.drawable.placeholder_image);
        }

        // Summary
        bookingDates.setText(formatDates(checkIn, checkOut));
        bookingGuest.setText(guests + " Guest" + (guests > 1 ? "s" : ""));
        bookingRoomType.setText(roomType);
        bookingPhone.setText(userPhone != null ? userPhone : "N/A");

        // Payment details
        priceAmount.setText("₹" + (pricePerNight * nights));
        platformFee.setText("₹" + platformFeeInt);
        totalPrice.setText("₹" + (pricePerNight * nights + platformFeeInt));

        // Confirm booking
        btnConfirmPay.setOnClickListener(v -> saveBooking());
    }

    private String formatDates(String start, String end) {
        if (start != null && end != null) {
            try {
                java.text.SimpleDateFormat api = new java.text.SimpleDateFormat("yyyy-MM-dd");
                java.text.SimpleDateFormat user = new java.text.SimpleDateFormat("dd MMM yyyy");
                java.util.Date d1 = api.parse(start);
                java.util.Date d2 = api.parse(end);
                String s1 = user.format(d1);
                String s2 = user.format(d2);
                String[] p1 = s1.split(" ");
                String[] p2 = s2.split(" ");
                if (p1.length == 3 && p2.length == 3 && p1[1].equals(p2[1]) && p1[2].equals(p2[2])) {
                    return p1[0] + " - " + p2[0] + " " + p2[1] + " " + p2[2];
                }
                return s1 + " - " + s2;
            } catch (Exception ignored) {}
        }
        return start + " - " + end;
    }

    private void saveBooking() {
        btnConfirmPay.setEnabled(false);

        String apiUrl = BASE_URL + "book_hotel.php";

        StringRequest request = new StringRequest(Request.Method.POST, apiUrl,
                response -> {
                    btnConfirmPay.setEnabled(true);
                    Log.d("ServerRawResponse", "Response: " + response);
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            Intent intent = new Intent(this, BookingConfirmationActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Invalid server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    btnConfirmPay.setEnabled(true);
                    Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_email", SessionManager.getInstance(CheckoutActivity.this).getEmail());
                params.put("hotel_id", hotelId);
                params.put("hotel_name", hotelNameStr);
                params.put("hotel_image", hotelImgUrl != null ? hotelImgUrl : "");
                params.put("check_in", checkIn);
                params.put("check_out", checkOut);
                params.put("adults", String.valueOf(adults));
                params.put("children", String.valueOf(children));
                params.put("room_type", roomType);
                params.put("total_price", String.valueOf(pricePerNight * nights + platformFeeInt));
                params.put("platform_fee", String.valueOf(platformFeeInt));
                params.put("nights", String.valueOf(nights));
                params.put("user_phone", userPhone != null ? userPhone : "");
                // ✅ Pass coordinates to backend too
                params.put("latitude", String.valueOf(latitude));
                params.put("longitude", String.valueOf(longitude));


                Log.d("CheckoutActivityParams", params.toString());
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public void onBackPressed() {
        // Always go Home
        super.onBackPressed();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
