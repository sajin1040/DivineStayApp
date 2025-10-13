package com.saveetha.divinestay;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.saveetha.divinestay.utils.SessionManager;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private EditText firstName, lastName, email, phone;
    private Button saveBtn, logoutBtn, deleteAccountBtn;
    private TextView privacyPolicyText;
    private ImageView backIcon;
    private SessionManager sessionManager;
    private String userId;

    private final String BASE_URL = Constants.BASE_URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = SessionManager.getInstance(this);
        userId = sessionManager.getUserId();

        firstName = findViewById(R.id.editFirstName);
        lastName = findViewById(R.id.editLastName);
        email = findViewById(R.id.editEmail);
        phone = findViewById(R.id.editPhone);
        saveBtn = findViewById(R.id.btnSaveChanges);
        logoutBtn = findViewById(R.id.btnLogout);
        deleteAccountBtn = findViewById(R.id.btnDeleteAccount);
        privacyPolicyText = findViewById(R.id.textPrivacyPolicy);
        backIcon = findViewById(R.id.backIcon);

        // Underline Privacy Policy TextView programmatically
        privacyPolicyText.setPaintFlags(privacyPolicyText.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        backIcon.setOnClickListener(v -> finish());

        saveBtn.setOnClickListener(v -> updateProfile());
        logoutBtn.setOnClickListener(v -> logoutUser());

        deleteAccountBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, DeleteAccountActivity.class);
            startActivity(intent);
        });

        privacyPolicyText.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        });

        fetchProfile();
    }

    private void fetchProfile() {
        String url = BASE_URL + "fetch_profile.php?user_id=" + userId;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        firstName.setText(obj.getString("first_name"));
                        lastName.setText(obj.getString("last_name"));
                        email.setText(obj.getString("email"));
                        phone.setText(obj.getString("phone_number"));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error fetching profile", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(this).add(request);
    }

    private void updateProfile() {
        String fname = firstName.getText().toString().trim();
        String lname = lastName.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPhone = phone.getText().toString().trim();

        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Updating...");
        dialog.show();

        String url = BASE_URL + "update_profile.php?user_id=" + userId
                + "&first_name=" + fname
                + "&last_name=" + lname
                + "&email=" + userEmail
                + "&phone=" + userPhone;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    dialog.dismiss();
                    if (response.trim().equals("success")) {
                        Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
        Volley.newRequestQueue(this).add(request);
    }

    private void logoutUser() {
        sessionManager.logout();
        Intent i = new Intent(ProfileActivity.this, LoginSignupActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
