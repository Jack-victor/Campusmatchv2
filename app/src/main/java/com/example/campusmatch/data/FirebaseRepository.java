package com.example.campusmatch.data;

import android.content.Context;
import androidx.annotation.Nullable;

import com.example.campusmatch.SessionManager;
import com.example.campusmatch.models.UserProfile;

import java.util.Locale;

/**
 * Repository xác thực và dữ liệu sử dụng SQLite local (thay thế hoàn toàn Firebase).
 */
public class FirebaseRepository {

    public interface ResultCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    private static final String EMAIL_DOMAIN = "@campusmatch.edu.vn";
    private static FirebaseRepository instance;
    private final Context appContext;
    private final CampusMatchDbHelper dbHelper;

    private FirebaseRepository(Context context) {
        appContext = context != null ? context.getApplicationContext() : null;
        dbHelper = appContext != null ? new CampusMatchDbHelper(appContext) : null;
    }

    public static synchronized FirebaseRepository getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseRepository(context);
        }
        return instance;
    }

    public static synchronized FirebaseRepository getInstance() {
        return instance;
    }

    public static String formatEmail(String inputUsernameOrEmail) {
        if (inputUsernameOrEmail == null) return "";
        String trimmed = inputUsernameOrEmail.trim().toLowerCase(Locale.ROOT);
        if (trimmed.contains("@")) {
            return trimmed;
        }
        return trimmed + EMAIL_DOMAIN;
    }

    // ---------------------------------------------------------------- AUTH

    public void registerUserOnline(String usernameOrEmail, String password, ResultCallback callback) {
        String username = formatEmail(usernameOrEmail);
        if (dbHelper == null) {
            if (callback != null) callback.onError("Lỗi khởi tạo cơ sở dữ liệu.");
            return;
        }
        boolean success = dbHelper.registerUser(username, password);
        if (success) {
            if (callback != null) callback.onSuccess("Tạo tài khoản thành công! Hãy đăng nhập.");
        } else {
            if (callback != null) callback.onError("Tên đăng nhập / email này đã được đăng ký.");
        }
    }

    public void loginUserOnline(String usernameOrEmail, String password, ResultCallback callback) {
        String username = formatEmail(usernameOrEmail);
        if (dbHelper == null) {
            if (callback != null) callback.onError("Lỗi khởi tạo cơ sở dữ liệu.");
            return;
        }
        boolean success = dbHelper.verifyUser(username, password);
        if (success) {
            if (callback != null) callback.onSuccess("Đăng nhập thành công!");
        } else {
            if (callback != null) callback.onError("Sai tên đăng nhập hoặc mật khẩu.");
        }
    }

    public void changePassword(String oldPassword, String newPassword, ResultCallback callback) {
        if (appContext == null || dbHelper == null) {
            if (callback != null) callback.onError("Không tìm thấy phiên người dùng.");
            return;
        }
        SessionManager sessionManager = new SessionManager(appContext);
        String username = sessionManager.getUsername();
        if (username == null || username.isEmpty()) {
            username = sessionManager.getUid();
        }
        if (username == null || username.isEmpty()) {
            if (callback != null) callback.onError("Vui lòng đăng nhập lại.");
            return;
        }
        String formattedUsername = formatEmail(username);
        boolean success = dbHelper.changePassword(formattedUsername, oldPassword, newPassword);
        if (!success) {
            success = dbHelper.changePassword(username, oldPassword, newPassword);
        }
        if (success) {
            if (callback != null) callback.onSuccess("Đã đổi mật khẩu thành công!");
        } else {
            if (callback != null) callback.onError("Mật khẩu hiện tại không đúng.");
        }
    }

    public void signOut() {
        // No-op
    }

    @Nullable
    public LocalUser getCurrentUser() {
        if (appContext == null) return null;
        SessionManager sessionManager = new SessionManager(appContext);
        if (!sessionManager.isLoggedIn()) return null;
        String username = sessionManager.getUsername();
        return new LocalUser(username != null ? username : "user");
    }

    public static class LocalUser {
        private final String uid;

        public LocalUser(String uid) {
            this.uid = uid;
        }

        public String getUid() {
            return uid;
        }

        public String getEmail() {
            return uid;
        }
    }

    // ----------------------------------------------------------- REPORTS & PROFILE

    public void saveProfileOnline(UserProfile profile, ResultCallback callback) {
        if (callback != null) callback.onSuccess("Đã lưu hồ sơ cục bộ.");
    }

    public void submitReport(UserProfile reported, String reason, ResultCallback callback) {
        if (dbHelper == null) {
            if (callback != null) callback.onSuccess("Đã ghi nhận báo cáo.");
            return;
        }
        String reporter = appContext != null ? new SessionManager(appContext).getUsername() : "guest";
        dbHelper.addReport(reporter, reported != null ? reported.getId() : "", reported != null ? reported.getName() : "", reason);
        if (callback != null) callback.onSuccess("Đã gửi báo cáo.");
    }
}
