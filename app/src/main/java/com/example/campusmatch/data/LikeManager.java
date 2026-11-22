package com.example.campusmatch.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.campusmatch.SessionManager;
import com.example.campusmatch.models.UserProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lưu Like / SuperLike / Pass / Match theo từng tài khoản và quyết định khi nào xảy ra Match.
 *
 * Quy tắc Match (dữ liệu demo): một hồ sơ chỉ "thích lại" bạn nếu nằm trong danh sách
 * {@link MockDataProvider#getSamplePendingLikes()}. Khi bạn thích đúng những hồ sơ này
 * (ở tab Khám phá, trang chi tiết hoặc tab Kết nối) thì Match; còn lại chỉ ghi nhận đã gửi lượt thích.
 * Khi có backend thật, chỉ cần thay hàm {@link #hasLikedMe} bằng truy vấn Firestore.
 */
public class LikeManager {

    public enum Result { MATCHED, LIKE_SENT }

    private static final String PREF_PREFIX = "pref_social_";
    private static final String KEY_LIKED = "liked";
    private static final String KEY_SUPER = "superliked";
    private static final String KEY_PASSED = "passed";
    private static final String KEY_DECLINED = "declined";
    private static final String KEY_MATCHED_ORDER = "matched_order"; // "p1,p3" - match mới nhất nằm cuối

    private static SharedPreferences prefs(Context context) {
        String userKey = new SessionManager(context).getUserKey();
        return context.getApplicationContext().getSharedPreferences(PREF_PREFIX + userKey, Context.MODE_PRIVATE);
    }

    private static Set<String> getSet(SharedPreferences p, String key) {
        return new HashSet<>(p.getStringSet(key, new HashSet<>()));
    }

    private static void addToSet(SharedPreferences p, String key, String id) {
        Set<String> set = getSet(p, key);
        set.add(id);
        p.edit().putStringSet(key, set).apply();
    }

    private static void removeFromSet(SharedPreferences p, String key, String id) {
        Set<String> set = getSet(p, key);
        if (set.remove(id)) {
            p.edit().putStringSet(key, set).apply();
        }
    }

    private static List<String> getMatchedIds(SharedPreferences p) {
        String raw = p.getString(KEY_MATCHED_ORDER, "");
        List<String> ids = new ArrayList<>();
        if (raw != null && !raw.isEmpty()) {
            ids.addAll(Arrays.asList(raw.split(",")));
        }
        return ids;
    }

    private static void addMatch(SharedPreferences p, String id) {
        List<String> ids = getMatchedIds(p);
        if (!ids.contains(id)) {
            ids.add(id);
            p.edit().putString(KEY_MATCHED_ORDER, android.text.TextUtils.join(",", ids)).apply();
        }
    }

    /** Hồ sơ này đã thích bạn (và bạn chưa từ chối)? Hiện dùng dữ liệu mẫu. */
    private static boolean hasLikedMe(SharedPreferences p, String profileId) {
        if (getSet(p, KEY_DECLINED).contains(profileId)) return false;
        for (UserProfile profile : MockDataProvider.getSamplePendingLikes()) {
            if (profile.getId().equals(profileId)) return true;
        }
        return false;
    }

    // ------------------------------------------------------------ ACTIONS

    public static Result likeProfile(Context context, UserProfile profile, boolean superLike) {
        SharedPreferences p = prefs(context);
        String id = profile.getId();

        removeFromSet(p, KEY_PASSED, id);

        if (getMatchedIds(p).contains(id) || hasLikedMe(p, id)) {
            addMatch(p, id);
            return Result.MATCHED;
        }
        addToSet(p, superLike ? KEY_SUPER : KEY_LIKED, id);
        return Result.LIKE_SENT;
    }

    /** Dùng ở tab Kết nối: người này đã thích bạn trước, bấm thích lại là Match. */
    public static void likeBack(Context context, UserProfile profile) {
        addMatch(prefs(context), profile.getId());
    }

    public static void declinePending(Context context, String profileId) {
        addToSet(prefs(context), KEY_DECLINED, profileId);
    }

    public static void pass(Context context, String profileId) {
        addToSet(prefs(context), KEY_PASSED, profileId);
    }

    public static void clearPasses(Context context) {
        prefs(context).edit().remove(KEY_PASSED).apply();
    }

    // ------------------------------------------------------------- QUERIES

    public static boolean isMatched(Context context, String profileId) {
        return getMatchedIds(prefs(context)).contains(profileId);
    }

    public static boolean hasLiked(Context context, String profileId) {
        SharedPreferences p = prefs(context);
        return getSet(p, KEY_LIKED).contains(profileId)
                || getSet(p, KEY_SUPER).contains(profileId)
                || getMatchedIds(p).contains(profileId);
    }

    public static boolean isActedOn(Context context, String profileId) {
        SharedPreferences p = prefs(context);
        return hasLiked(context, profileId) || getSet(p, KEY_PASSED).contains(profileId);
    }

    public static boolean hasPasses(Context context) {
        return !getSet(prefs(context), KEY_PASSED).isEmpty();
    }

    /** Những người đã thích bạn mà bạn chưa Match / chưa từ chối. */
    public static List<UserProfile> getPendingLikes(Context context) {
        SharedPreferences p = prefs(context);
        List<String> matched = getMatchedIds(p);
        Set<String> declined = getSet(p, KEY_DECLINED);

        List<UserProfile> result = new ArrayList<>();
        for (UserProfile profile : MockDataProvider.getSamplePendingLikes()) {
            if (!matched.contains(profile.getId()) && !declined.contains(profile.getId())) {
                result.add(profile);
            }
        }
        return result;
    }

    /** Danh sách Match, mới nhất đứng đầu. */
    public static List<UserProfile> getMatchedProfiles(Context context) {
        List<String> ids = getMatchedIds(prefs(context));
        List<UserProfile> result = new ArrayList<>();
        for (int i = ids.size() - 1; i >= 0; i--) {
            UserProfile profile = MockDataProvider.findProfileById(ids.get(i));
            if (profile != null) result.add(profile);
        }
        return result;
    }

    public static int countMatches(Context context) {
        return getMatchedIds(prefs(context)).size();
    }

    public static int countLikesReceived(Context context) {
        SharedPreferences p = prefs(context);
        int total = MockDataProvider.getSamplePendingLikes().size();
        return Math.max(0, total - getSet(p, KEY_DECLINED).size());
    }
}
