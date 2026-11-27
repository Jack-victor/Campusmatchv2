package com.example.campusmatch.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.campusmatch.R;
import com.example.campusmatch.SessionManager;
import com.example.campusmatch.models.UserProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockDataProvider {

    private static final String PREF_MY_PROFILE = "pref_my_profile_data";
    private static final String KEY_NAME = "key_my_name";
    private static final String KEY_AGE = "key_my_age";
    private static final String KEY_LOCATION = "key_my_location";
    private static final String KEY_SCHOOL = "key_my_school";
    private static final String KEY_MAJOR = "key_my_major";
    private static final String KEY_BIO = "key_my_bio";
    private static final String KEY_INTERESTS = "key_my_interests";
    private static final String KEY_CUSTOM_AVATAR = "key_custom_avatar_uri";
    private static final String KEY_CUSTOM_PHOTO_PREFIX = "key_custom_photo_";

    public static List<UserProfile> getSampleProfiles() {
        List<UserProfile> profiles = new ArrayList<>();

        List<Integer> samplePhotos1 = Arrays.asList(
                R.drawable.bg_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_gradient
        );

        List<Integer> samplePhotos2 = Arrays.asList(
                R.drawable.bg_brand_gradient,
                R.drawable.bg_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_gradient
        );

        UserProfile p1 = new UserProfile(
                "p1",
                "Minh Anh",
                20,
                "Thủ Đức, TP.HCM",
                "ĐHQG TP.HCM",
                "🏢 Công nghệ thông tin - Trường ĐH Bách Khoa",
                "Thích những cuộc trò chuyện ý nghĩa, những bữa cà phê ngon và những chuyến đi xa.\nHiện tại đang tập trung học và phát triển bản thân.\nRất vui được làm quen! 😊",
                Arrays.asList("☕ Cà phê", "🎸 Guitar", "✈️ Du lịch", "📚 Đọc sách"),
                92,
                R.drawable.bg_gradient,
                samplePhotos1,
                true
        );
        p1.setDistanceKm(0.8);
        profiles.add(p1);

        UserProfile p2 = new UserProfile(
                "p2",
                "Bảo Ngọc",
                21,
                "Quận 1, TP.HCM",
                "ĐHQG TP.HCM",
                "🎨 Thiết kế Đồ họa - Trường ĐH Khoa học Tự nhiên",
                "Đam mê art, chụp ảnh film và âm nhạc Indie. Thường xuyên thức đêm deadline 🎨.\nCần tìm đồng đội đi cà phê học bài cùng!",
                Arrays.asList("🎨 Vẽ tranh", "📷 Ảnh Film", "🎧 Indie Music", "🐱 Yêu mèo"),
                88,
                R.drawable.bg_brand_gradient,
                samplePhotos2,
                true
        );
        p2.setDistanceKm(1.5);
        profiles.add(p2);

        UserProfile p3 = new UserProfile(
                "p3",
                "Khánh Linh",
                19,
                "Bình Thạnh, TP.HCM",
                "ĐHQG TP.HCM",
                "🌐 Ngôn ngữ Anh - Trường ĐH KHXH&NV",
                "Yêu thích ngoại ngữ, du lịch trải nghiệm và ẩm thực đường phố.\nRất thích giao lưu học hỏi và tìm bạn học chung IELTS 📖",
                Arrays.asList("🇬🇧 English", "🍜 Ăn uống", "🎬 Xem phim", "🏸 Cầu lông"),
                95,
                R.drawable.bg_gradient,
                samplePhotos1,
                true
        );
        p3.setDistanceKm(2.4);
        profiles.add(p3);

        UserProfile p4 = new UserProfile(
                "p4",
                "Hoàng Nam",
                22,
                "Thủ Đức, TP.HCM",
                "ĐHQG TP.HCM",
                "💻 Khoa học Máy tính - Trường ĐH Công nghệ Thông tin",
                "Thích lập trình, chơi game Esport và tập Gym 💪.\nTìm người cùng gu âm nhạc hoặc đi cafe cuối tuần!",
                Arrays.asList("💻 Coding", "🎮 Esport", "🏋️ Gym", "☕ Cà phê"),
                85,
                R.drawable.bg_brand_gradient,
                samplePhotos2,
                false
        );
        p4.setDistanceKm(0.4);
        profiles.add(p4);

        UserProfile p5 = new UserProfile(
                "p5",
                "Thanh Thảo",
                20,
                "Quận 3, TP.HCM",
                "ĐHQG TP.HCM",
                "📈 Kinh tế Quốc tế - Trường ĐH Kinh tế - Luật",
                "Vui vẻ, hòa đồng, hay cười. Thích nấu ăn, đi phượt và nghe Podcast 🎙️.",
                Arrays.asList("🍳 Nấu ăn", "🎙️ Podcast", "🏕️ Cắm trại", "🎶 Pop Music"),
                90,
                R.drawable.bg_gradient,
                samplePhotos1,
                true
        );
        p5.setDistanceKm(3.1);
        profiles.add(p5);

        return profiles;
    }

    public static UserProfile findProfileById(String id) {
        if (id == null) return null;
        for (UserProfile profile : getSampleProfiles()) {
            if (id.equals(profile.getId())) return profile;
        }
        return null;
    }

    /** Hồ sơ của tôi được lưu riêng cho từng tài khoản đăng nhập. */
    private static SharedPreferences myProfilePrefs(Context context) {
        String userKey = new SessionManager(context).getUserKey();
        return context.getApplicationContext().getSharedPreferences(PREF_MY_PROFILE + "_" + userKey, Context.MODE_PRIVATE);
    }

    private static String defaultDisplayName(SessionManager session) {
        String username = session.getUsername();
        if (username == null || username.isEmpty()) return "Bạn";
        int at = username.indexOf('@');
        return at > 0 ? username.substring(0, at) : username;
    }

    public static List<UserProfile> getSamplePendingLikes() {
        List<UserProfile> profiles = getSampleProfiles();
        List<UserProfile> pendingLikes = new ArrayList<>();

        if (profiles.size() >= 5) {
            profiles.get(0).setMatchPercentage(98); // Minh Anh - Super Like
            profiles.get(1).setMatchPercentage(88); // Bảo Ngọc - Like
            profiles.get(2).setMatchPercentage(95); // Khánh Linh - Like
            profiles.get(4).setMatchPercentage(90); // Thanh Thảo - Super Like

            pendingLikes.add(profiles.get(0));
            pendingLikes.add(profiles.get(1));
            pendingLikes.add(profiles.get(2));
            pendingLikes.add(profiles.get(4));
        }

        return pendingLikes;
    }

    public static UserProfile getMyProfile(Context context) {
        SharedPreferences prefs = myProfilePrefs(context);
        SessionManager session = new SessionManager(context);

        String savedName = prefs.getString(KEY_NAME, defaultDisplayName(session));
        int savedAge = prefs.getInt(KEY_AGE, 21);
        String savedLocation = prefs.getString(KEY_LOCATION, "Thủ Đức, TP.HCM");
        String savedSchool = prefs.getString(KEY_SCHOOL, "ĐH Bách Khoa - ĐHQG TP.HCM");
        String savedMajor = prefs.getString(KEY_MAJOR, "💻 Công nghệ Thông tin");
        String savedBio = prefs.getString(KEY_BIO, "Xin chào! Mình là sinh viên Bách Khoa, yêu thích công nghệ, lập trình Android và đi cà phê cuối tuần ☕.");
        String rawInterests = prefs.getString(KEY_INTERESTS, "💻 Coding,☕ Cà phê,🎸 Guitar,🏋️ Gym");

        String customAvatar = prefs.getString(KEY_CUSTOM_AVATAR, null);
        List<String> customPhotos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String photoUri = prefs.getString(KEY_CUSTOM_PHOTO_PREFIX + i, null);
            if (photoUri != null) {
                customPhotos.add(photoUri);
            }
        }

        List<String> interestsList = new ArrayList<>(Arrays.asList(rawInterests.split(",")));

        List<Integer> myPhotos = Arrays.asList(
                R.drawable.bg_gradient,
                R.drawable.bg_brand_gradient,
                R.drawable.bg_main_header_gradient,
                R.drawable.bg_gradient,
                R.drawable.bg_brand_gradient
        );

        UserProfile profile = new UserProfile(
                session.getUserKey(),
                savedName,
                savedAge,
                savedLocation,
                savedSchool,
                savedMajor,
                savedBio,
                interestsList,
                100,
                R.drawable.bg_gradient,
                myPhotos,
                true
        );

        profile.setCustomAvatarUri(customAvatar);
        if (!customPhotos.isEmpty()) {
            profile.setCustomPhotoUriList(customPhotos);
        }

        return profile;
    }

    public static void saveMyProfile(Context context, UserProfile profile) {
        SharedPreferences prefs = myProfilePrefs(context);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString(KEY_NAME, profile.getName());
        editor.putInt(KEY_AGE, profile.getAge());
        editor.putString(KEY_LOCATION, profile.getLocation());
        editor.putString(KEY_SCHOOL, profile.getSchool());
        editor.putString(KEY_MAJOR, profile.getMajor());
        editor.putString(KEY_BIO, profile.getBio());

        if (profile.getCustomAvatarUri() != null) {
            editor.putString(KEY_CUSTOM_AVATAR, profile.getCustomAvatarUri());
        }

        if (profile.getCustomPhotoUriList() != null) {
            List<String> photos = profile.getCustomPhotoUriList();
            for (int i = 0; i < Math.min(photos.size(), 10); i++) {
                editor.putString(KEY_CUSTOM_PHOTO_PREFIX + i, photos.get(i));
            }
        }

        if (profile.getInterests() != null && !profile.getInterests().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < profile.getInterests().size(); i++) {
                sb.append(profile.getInterests().get(i).trim());
                if (i < profile.getInterests().size() - 1) {
                    sb.append(",");
                }
            }
            editor.putString(KEY_INTERESTS, sb.toString());
        }

        editor.apply();
    }
}
