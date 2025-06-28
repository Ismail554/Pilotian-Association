package com.innovationIT.fulgazipilotassociation.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "FulgaziPilotPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_USER_TYPE = "user_type";

    // Developer flag to control session persistence
    private static final boolean ENABLE_SESSION_PERSISTENCE = true; // Set to false to disable session persistence

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void setLogin(boolean isLoggedIn) {
        if (ENABLE_SESSION_PERSISTENCE) {
            editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
            editor.commit();
        }
    }

    public boolean isLoggedIn() {
        if (!ENABLE_SESSION_PERSISTENCE) {
            return false;
        }
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void saveLoginCredentials(String mobile, String password) {
        if (ENABLE_SESSION_PERSISTENCE) {
            editor.putString(KEY_MOBILE, mobile);
            editor.putString(KEY_PASSWORD, password);
            editor.commit();
        }
    }

    public void saveToken(String token) {
        if (ENABLE_SESSION_PERSISTENCE) {
            editor.putString(KEY_ACCESS_TOKEN, token);
            editor.commit();
        }
    }

    public String getMobile() {
        return pref.getString(KEY_MOBILE, "");
    }

    public String getPassword() {
        return pref.getString(KEY_PASSWORD, "");
    }

    public String getToken() {
        return pref.getString(KEY_ACCESS_TOKEN, "");
    }

    public void saveUserType(int userType) {
        if (ENABLE_SESSION_PERSISTENCE) {
            editor.putInt(KEY_USER_TYPE, userType);
            editor.commit();
        }
    }

    public int getUserType() {

        return pref.getInt(KEY_USER_TYPE, 0);
    }

    public String getUserTypeString() {
        int userType = getUserType();
        switch (userType) {
            case 1:
                return "Admin";
            case 2:
                return "Committee";
            case 3:
                return "Member";
            default:
                return "Unknown";
        }
    }

    public void clearSession() {
        editor.clear();
        editor.commit();
    }

    // Method to check if session persistence is enabled
    public boolean isSessionPersistenceEnabled() {
        return ENABLE_SESSION_PERSISTENCE;
    }
} 