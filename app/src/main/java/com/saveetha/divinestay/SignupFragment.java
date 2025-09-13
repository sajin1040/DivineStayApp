package com.saveetha.divinestay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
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
import com.saveetha.divinestay.utils.UserManager;

import org.json.JSONException;
import org.json.JSONObject;

public class SignupFragment extends Fragment {

    private EditText firstNameEditText, lastNameEditText, emailEditText, phoneEditText, passwordEditText, reenterPasswordEditText;
    private ImageView eyeIcon1, eyeIcon2;
    private Button signupButton;
    private boolean isPasswordVisible1 = false, isPasswordVisible2 = false;
    private ProgressBar progressBar;

    private static final String SIGNUP_URL = Constants.BASE_URL + "signup.php";
    private static final String PREF_NAME = "DivineStayPrefs";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        firstNameEditText = view.findViewById(R.id.firstNameEditText);
        lastNameEditText = view.findViewById(R.id.lastNameEditText);
        emailEditText = view.findViewById(R.id.signUpEmailEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        passwordEditText = view.findViewById(R.id.signUpPasswordEditText);
        reenterPasswordEditText = view.findViewById(R.id.reenterPasswordEditText);
        eyeIcon1 = view.findViewById(R.id.eyeIcon1);
        eyeIcon2 = view.findViewById(R.id.eyeIcon2);
        signupButton = view.findViewById(R.id.signupButton);
        progressBar = view.findViewById(R.id.signupProgressBar);

        signupButton.setOnClickListener(v -> validateInputs());

        eyeIcon1.setOnClickListener(v -> togglePasswordVisibility(passwordEditText, eyeIcon1, 1));
        eyeIcon2.setOnClickListener(v -> togglePasswordVisibility(reenterPasswordEditText, eyeIcon2, 2));

        return view;
    }

    private void validateInputs() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String rePassword = reenterPasswordEditText.getText().toString();

        clearErrors();

        boolean hasError = false;

        if (TextUtils.isEmpty(firstName)) {
            firstNameEditText.setError("First name is required");
            if (!hasError) {
                firstNameEditText.requestFocus();
                hasError = true;
            }
        }

        if (TextUtils.isEmpty(lastName)) {
            lastNameEditText.setError("Last name is required");
            if (!hasError) {
                lastNameEditText.requestFocus();
                hasError = true;
            }
        }

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            if (!hasError) {
                emailEditText.requestFocus();
                hasError = true;
            }
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email");
            if (!hasError) {
                emailEditText.requestFocus();
                hasError = true;
            }
        }

        if (TextUtils.isEmpty(phone)) {
            phoneEditText.setError("Phone number is required");
            if (!hasError) {
                phoneEditText.requestFocus();
                hasError = true;
            }
        } else if (phone.length() != 10) {
            phoneEditText.setError("Enter a valid 10-digit phone number");
            if (!hasError) {
                phoneEditText.requestFocus();
                hasError = true;
            }
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            if (!hasError) {
                passwordEditText.requestFocus();
                hasError = true;
            }
        } else if (password.length() < 8) {
            passwordEditText.setError("Password must be at least 8 characters");
            if (!hasError) {
                passwordEditText.requestFocus();
                hasError = true;
            }
        }

        if (TextUtils.isEmpty(rePassword)) {
            reenterPasswordEditText.setError("Please re-enter password");
            if (!hasError) {
                reenterPasswordEditText.requestFocus();
                hasError = true;
            }
        } else if (!password.equals(rePassword)) {
            reenterPasswordEditText.setError("Passwords do not match");
            if (!hasError) {
                reenterPasswordEditText.requestFocus();
                hasError = true;
            }
        }

        if (!hasError) {
            performSignup(firstName, lastName, email, phone, password);
        }
    }

    private void clearErrors() {
        firstNameEditText.setError(null);
        lastNameEditText.setError(null);
        emailEditText.setError(null);
        phoneEditText.setError(null);
        passwordEditText.setError(null);
        reenterPasswordEditText.setError(null);
    }

    private void performSignup(String firstName, String lastName, String email, String phone, String password) {
        progressBar.setVisibility(View.VISIBLE);
        signupButton.setEnabled(false);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("first_name", firstName);
            requestBody.put("last_name", lastName);
            requestBody.put("email", email);
            requestBody.put("phone_number", phone);  // key name changed here
            requestBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
            progressBar.setVisibility(View.GONE);
            signupButton.setEnabled(true);
            Toast.makeText(getContext(), "Error creating request", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                SIGNUP_URL,
                requestBody,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    signupButton.setEnabled(true);

                    try {
                        boolean success = response.getBoolean("success");
                        String message = response.getString("message");

                        if (success) {
                            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();

                            if (response.has("user")) {
                                saveUserSession(response.getJSONObject("user"), email);
                                fetchUserDetails(email);
                            } else {
                                saveBasicSession(email);
                            }

                            Intent intent = new Intent(requireContext(), HomeActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            requireActivity().finish();
                        } else {
                            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    signupButton.setEnabled(true);
                    String errorMessage = "Signup failed";
                    if (error.networkResponse != null) {
                        if (error.networkResponse.statusCode == 404) {
                            errorMessage = "Server not found. Check your connection.";
                        } else if (error.networkResponse.statusCode == 500) {
                            errorMessage = "Server error. Please try again later.";
                        }
                    }
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                }
        );

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void saveUserSession(JSONObject user, String email) {
        if (getActivity() == null) return;

        SharedPreferences sharedPref = requireActivity().getSharedPreferences(PREF_NAME, requireContext().MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        try {
            editor.putBoolean("remember", true);
            editor.putString("email", email);
            editor.putString("user_id", user.optString("id", ""));
            editor.putString("first_name", user.optString("first_name", ""));
            editor.putString("last_name", user.optString("last_name", ""));
            editor.putString("phone", user.optString("phone_number", "")); // changed here too
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
            saveBasicSession(email);
        }
    }

    private void saveBasicSession(String email) {
        if (getActivity() == null) return;

        SharedPreferences sharedPref = requireActivity().getSharedPreferences(PREF_NAME, requireContext().MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putBoolean("remember", true);
        editor.putString("email", email);
        editor.apply();
    }

    private void togglePasswordVisibility(EditText editText, ImageView eyeIcon, int which) {
        boolean isVisible = (which == 1) ? isPasswordVisible1 : isPasswordVisible2;

        if (isVisible) {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            eyeIcon.setImageResource(R.drawable.ic_eye);
        } else {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            eyeIcon.setImageResource(R.drawable.ic_eye_on);
        }

        if (which == 1) isPasswordVisible1 = !isPasswordVisible1;
        else isPasswordVisible2 = !isPasswordVisible2;

        editText.setSelection(editText.getText().length());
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
                    Toast.makeText(getContext(), "Failed to load user details", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
