package com.saveetha.divinestay;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.saveetha.divinestay.utils.SessionManager;
import com.saveetha.divinestay.utils.UserManager;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginFragment extends Fragment {

    private static final String TAG = "LoginFragment";

    private EditText emailEditText, passwordEditText;
    private ProgressBar loginProgressBar;
    private Button loginButton;
    private CheckBox rememberMeCheckBox;
    private ImageView eyeIcon;
    private boolean passwordVisible = false;

    private static final String LOGIN_URL = Constants.BASE_URL + "login.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        emailEditText = view.findViewById(R.id.emailEditText);
        passwordEditText = view.findViewById(R.id.passwordEditText);
        loginProgressBar = view.findViewById(R.id.loginProgressBar);
        loginButton = view.findViewById(R.id.loginButton);
        rememberMeCheckBox = view.findViewById(R.id.rememberMeCheckBox);
        eyeIcon = view.findViewById(R.id.eyeIcon);

        eyeIcon.setOnClickListener(v -> togglePasswordVisibility());

        loginButton.setOnClickListener(v -> attemptLogin());

        return view;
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

    private void attemptLogin() {
        final String email = emailEditText.getText().toString().trim();
        final String password = passwordEditText.getText().toString();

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

        loginProgressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("email", email);
            requestBody.put("password", password);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, LOGIN_URL, requestBody,
                    response -> {
                        loginProgressBar.setVisibility(View.GONE);
                        loginButton.setEnabled(true);

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");
                            Log.d(TAG, "Login response: success=" + success + ", message=" + message);

                            if (success) {
                                JSONObject user = response.getJSONObject("user");
                                Log.d(TAG, "User data received: " + user.toString());

                                if (rememberMeCheckBox.isChecked()) {
                                    saveUserSession(user);
                                } else {
                                    Log.d(TAG, "Remember me not checked, session not saved");
                                }

                                // Fetch full user profile info before navigating
                                fetchUserDetails(email);

                            } else {
                                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Response parsing error", Toast.LENGTH_LONG).show();
                        }
                    },
                    error -> {
                        loginProgressBar.setVisibility(View.GONE);
                        loginButton.setEnabled(true);

                        String errMsg = "No internet connection";
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            errMsg = "Server error: " + statusCode;
                        }
                        Toast.makeText(getContext(), errMsg, Toast.LENGTH_LONG).show();
                    });

            Volley.newRequestQueue(requireContext()).add(request);

        } catch (JSONException e) {
            e.printStackTrace();
            loginProgressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
            Toast.makeText(getContext(), "Failed to create login request", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveUserSession(JSONObject user) {
        try {
            SessionManager sessionManager = SessionManager.getInstance(requireContext());
            String userId = user.optString("id");
            String email = user.optString("email");
            Log.d(TAG, "Saving session: userId=" + userId + ", email=" + email);
            sessionManager.saveUserSession(userId, email);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error saving session: " + e.getMessage());
        }
    }

    private void fetchUserDetails(String email) {
        final String url = Constants.BASE_URL + "get_user_details.php?email=" + email;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONObject data = response.getJSONObject("data");
                            // Store in UserManager singleton
                            UserManager.getInstance().setUserData(
                                    data.getString("id"),
                                    data.getString("first_name"),
                                    data.getString("last_name"),
                                    data.getString("email"),
                                    data.getString("phone_number"),
                                    data.getString("password")
                            );
                            // Navigate to HomeActivity after fetching profile
                            Intent intent = new Intent(requireContext(), HomeActivity.class);
                            startActivity(intent);
                            requireActivity().finish();
                        } else {
                            Toast.makeText(getContext(), response.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Failed to parse user details", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(getContext(), "Failed to load userF details", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
