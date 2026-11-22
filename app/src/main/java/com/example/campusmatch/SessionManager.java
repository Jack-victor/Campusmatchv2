package com.example.campusmatch;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lưu phiên đăng nhập cục bộ. Phiên CHỈ được tạo sau khi Firebase Auth xác thực thành công.
 */
public class SessionManager {

    private static final String PREF_NAME = "CampusMatchSession";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_UID = "uid";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createLoginSession(String username, String uid) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USERNAME, username)
                .putString(KEY_UID, uid)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isGuest() {
        return !isLoggedIn();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public String getUid() {
        return prefs.getString(KEY_UID, null);
    }

    /**
     * Khóa dùng để tách dữ liệu cục bộ (hồ sơ, like, chặn, chat) theo từng tài khoản.
     */
    public String getUserKey() {
        String raw = getUid();
        if (raw == null || raw.isEmpty()) raw = getUsername();
        if (raw == null || raw.isEmpty()) raw = "guest";
        return raw.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
