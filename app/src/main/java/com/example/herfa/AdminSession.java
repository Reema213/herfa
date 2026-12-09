package com.example.herfa;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers admin mode in SharedPreferences (Lab 8) and ends it after 15 minutes.
public class AdminSession {

    private static final String PREFS_NAME = "herfa_admin";
    private static final String KEY_IS_ADMIN = "is_admin";
    private static final String KEY_LOGIN_TIME = "login_time";
    private static final String ADMIN_PIN = "1234";
    private static final long SESSION_LENGTH = 15 * 60 * 1000; // 15 minutes in milliseconds

    // True only if the admin logged in less than 15 minutes ago.
    public static boolean isAdmin(Context context) {
        SharedPreferences prefs = getPrefs(context);
        if (!prefs.getBoolean(KEY_IS_ADMIN, false)) {
            return false;
        }
        long loginTime = prefs.getLong(KEY_LOGIN_TIME, 0);
        if (System.currentTimeMillis() - loginTime > SESSION_LENGTH) {
            logout(context);
            return false;
        }
        return true;
    }

    // Checks the PIN; if correct, saves admin mode and the login time.
    public static boolean login(Context context, String pin) {
        if (ADMIN_PIN.equals(pin)) {
            getPrefs(context).edit()
                    .putBoolean(KEY_IS_ADMIN, true)
                    .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
                    .apply();
            return true;
        }
        return false;
    }

    // Turns admin mode off.
    public static void logout(Context context) {
        getPrefs(context).edit().putBoolean(KEY_IS_ADMIN, false).apply();
    }

    // The app's private settings file.
    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}