package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class DeleteAccountActivity extends AppCompatActivity {

    private static final String TAG = "DeleteAccountActivity";

    private EditText emailEditText, passwordEditText, reasonEditText;
    private ProgressBar deleteProgressBar;
    private Button deleteAccountButton;
    private ImageView eyeIcon, backIcon;
    private boolean passwordVisible = false;

    private static final String DELETE_ACCOUNT_URL = Constants.BASE_URL + "delete_account.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_account);

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        reasonEditText = findViewById(R.id.reasonEditText);
        deleteProgressBar = findViewById(R.id.deleteProgressBar);
        deleteAccountButton = findViewById(R.id.deleteAccountButton);
        eyeIcon = findViewById(R.id.eyeIcon);
        backIcon = findViewById(R.id.backIcon);

        // Back button closes the activity
        backIcon.setOnClickListener(v -> finish());

        // Toggle password visibility
        eyeIcon.setOnClickListener(v -> togglePasswordVisibility());

        // Trigger account deletion attempt
        deleteAccountButton.setOnClickListener(v -> attemptDeleteAccount());
    }

    private void togglePasswordVisibility() {
        int cursorPos = passwordEditText.getSelectionStart();
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            passwordEditText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            eyeIcon.setImageResource(R.drawable.ic_eye_on);
        } else {
            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            eyeIcon.setImageResource(R.drawable.ic_eye);
        }
        passwordEditText.setSelection(cursorPos);
    }

    private void attemptDeleteAccount() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String reason = reasonEditText.getText().toString().trim(); // optional

        if (email.isEmpty()) {
            emailEditText.setError("Email is required");
            emailEditText.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Password is required");
            passwordEditText.requestFocus();
            return;
        }

        deleteProgressBar.setVisibility(ProgressBar.VISIBLE);
        deleteAccountButton.setEnabled(false);

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("email", email);
            requestBody.put("password", password);
            requestBody.put("reason", reason);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, DELETE_ACCOUNT_URL, requestBody,
                    response -> {
                        deleteProgressBar.setVisibility(ProgressBar.GONE);
                        deleteAccountButton.setEnabled(true);

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");
                            Log.d(TAG, "Delete response: success=" + success + ", message=" + message);

                            if (success) {
                                Toast.makeText(DeleteAccountActivity.this,
                                        "Account deleted successfully", Toast.LENGTH_LONG).show();

                                // Redirect to login after account deletion
                                Intent intent = new Intent(DeleteAccountActivity.this, LoginSignupActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(DeleteAccountActivity.this, message, Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(DeleteAccountActivity.this, "Response parsing error", Toast.LENGTH_LONG).show();
                        }
                    },
                    error -> {
                        deleteProgressBar.setVisibility(ProgressBar.GONE);
                        deleteAccountButton.setEnabled(true);

                        String errMsg = "No internet connection";
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            errMsg = "Server error: " + statusCode;
                        }
                        Toast.makeText(DeleteAccountActivity.this, errMsg, Toast.LENGTH_LONG).show();
                    });

            Volley.newRequestQueue(this).add(request);

        } catch (JSONException e) {
            e.printStackTrace();
            deleteProgressBar.setVisibility(ProgressBar.GONE);
            deleteAccountButton.setEnabled(true);
            Toast.makeText(this, "Failed to create request", Toast.LENGTH_SHORT).show();
        }
    }
}
