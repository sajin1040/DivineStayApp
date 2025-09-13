package com.saveetha.divinestay.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SessionManager {
    private static final String TAG = "SessionManager";

    private static SessionManager instance;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private static final String PREF_NAME = "loginSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";

    private Context context;

    private SessionManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
            Log.d(TAG, "SessionManager instance created");
        }
        return instance;
    }

    public void saveUserSession(String userId, String userEmail) {
        Log.d(TAG, "Saving user session: userId=" + userId + ", email=" + userEmail);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_EMAIL, userEmail);
        editor.apply();
    }

    public String getUserId() {
        String userId = sharedPreferences.getString(KEY_USER_ID, null);
        Log.d(TAG, "Retrieved userId: " + userId);
        return userId;
    }

    public String getEmail() {
        String email = sharedPreferences.getString(KEY_USER_EMAIL, null);
        Log.d(TAG, "Retrieved email: " + email);
        return email;
    }

    public void logout() {
        Log.d(TAG, "Clearing session");
        editor.clear();
        editor.apply();
    }
}
