package com.example.campusmatch.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.campusmatch.SessionManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Danh sách người bị chặn, lưu theo ID hồ sơ và tách riêng cho từng tài khoản đăng nhập.
 */
public class BlockManager {

    private static final String PREF_BLOCK_MANAGER = "pref_block_manager_data";
    private static final String KEY_BLOCKED_PREFIX = "key_blocked_user_ids_";

    private static String key(Context context) {
        return KEY_BLOCKED_PREFIX + new SessionManager(context).getUserKey();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_BLOCK_MANAGER, Context.MODE_PRIVATE);
    }

    public static void blockUser(Context context, String profileId) {
        if (context == null || profileId == null) return;
        SharedPreferences prefs = prefs(context);
        Set<String> blocked = new HashSet<>(prefs.getStringSet(key(context), new HashSet<>()));
        blocked.add(profileId);
        prefs.edit().putStringSet(key(context), blocked).apply();
    }

    public static void unblockUser(Context context, String profileId) {
        if (context == null || profileId == null) return;
        SharedPreferences prefs = prefs(context);
        Set<String> blocked = new HashSet<>(prefs.getStringSet(key(context), new HashSet<>()));
        blocked.remove(profileId);
        prefs.edit().putStringSet(key(context), blocked).apply();
    }

    public static boolean isUserBlocked(Context context, String profileId) {
        if (context == null || profileId == null) return false;
        return prefs(context).getStringSet(key(context), new HashSet<>()).contains(profileId);
    }
}
