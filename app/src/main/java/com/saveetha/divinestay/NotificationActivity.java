package com.saveetha.divinestay;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.saveetha.divinestay.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<NotificationModel> notificationList;
    private ImageView backButton;
    private TextView clearAllButton;

    private static final String NOTIFICATION_URL = Constants.BASE_URL + "get_notifications.php";
    private static final String CLEAR_ALL_URL = Constants.BASE_URL + "clear_all_notifications.php";

    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        recyclerView = findViewById(R.id.notificationRecyclerView);
        backButton = findViewById(R.id.backButton);
        clearAllButton = findViewById(R.id.clearAllButton);

        // Set Clear All button text color to 50% black (#80000000)
        clearAllButton.setTextColor(0x80000000);

        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Fetch user ID from SessionManager (like FavoritesActivity)
        SessionManager sessionManager = SessionManager.getInstance(this);
        String userIdStr = sessionManager.getUserId();
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                userId = Integer.parseInt(userIdStr);
            } catch (NumberFormatException e) {
                userId = -1;
            }
        }

        if (userId != -1) {
            new FetchNotificationsTask(userId).execute();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }

        backButton.setOnClickListener(v -> finish());

        clearAllButton.setOnClickListener(v -> {
            if (userId != -1) {
                new ClearAllNotificationsTask(userId).execute();
            } else {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // AsyncTask to fetch notifications
    private class FetchNotificationsTask extends AsyncTask<Void, Void, String> {
        private final int userId;

        FetchNotificationsTask(int userId) {
            this.userId = userId;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(NOTIFICATION_URL + "?user_id=" + userId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();
                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String response) {
            if (response == null) {
                Toast.makeText(NotificationActivity.this, "Failed to fetch notifications", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONArray jsonArray = new JSONArray(response);
                notificationList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject item = jsonArray.getJSONObject(i);
                    String type = item.getString("type");
                    String createdAt = item.getString("created_at");

                    // Customize title/message based on notification type
                    String title = item.optString("title", generateTitle(type));
                    String message = item.optString("message", generateMessage(type));

                    notificationList.add(new NotificationModel(title, message, createdAt));

                }
                adapter.notifyDataSetChanged();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(NotificationActivity.this, "Error parsing notifications", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // AsyncTask to clear all notifications
    private class ClearAllNotificationsTask extends AsyncTask<Void, Void, Boolean> {
        private final int userId;

        ClearAllNotificationsTask(int userId) {
            this.userId = userId;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                URL url = new URL(CLEAR_ALL_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "user_id=" + userId;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                return (responseCode == HttpURLConnection.HTTP_OK);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                notificationList.clear();
                adapter.notifyDataSetChanged();
                Toast.makeText(NotificationActivity.this, "All notifications cleared", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(NotificationActivity.this, "Failed to clear notifications", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String generateTitle(String type) {
        switch (type) {
            case "booking_update":
                return "Booking Update";
            case "promotion":
                return "Promotion";
            default:
                return "Notification";
        }
    }

    private String generateMessage(String type) {
        switch (type) {
            case "booking_update":
                return "Your booking status has been updated.";
            case "promotion":
                return "Check out our latest promotions!";
            default:
                return "You have a new notification.";
        }
    }
}
