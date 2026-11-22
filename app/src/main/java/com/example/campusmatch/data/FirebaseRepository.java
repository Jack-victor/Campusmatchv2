package com.example.campusmatch.data;

import androidx.annotation.Nullable;

import com.example.campusmatch.models.UserProfile;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cầu nối tới Firebase: Auth (đăng ký / đăng nhập / đổi mật khẩu), Firestore (đồng bộ hồ sơ, báo cáo).
 * Tự động chuyển sang Chế độ Demo nếu chưa cấu hình Firebase Console thật.
 * Mọi callback đều chạy trên main thread.
 */
public class FirebaseRepository {

    public interface ResultCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    private static final String EMAIL_DOMAIN = "@campusmatch.edu.vn";

    private static FirebaseRepository instance;
    private final FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    private FirebaseRepository() {
        FirebaseAuth authInstance = null;
        try {
            authInstance = FirebaseAuth.getInstance();
        } catch (Exception ignored) {}
        mAuth = authInstance;

        try {
            mFirestore = FirebaseFirestore.getInstance();
        } catch (Exception ignored) {
            mFirestore = null;
        }
    }

    public static synchronized FirebaseRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseRepository();
        }
        return instance;
    }

    /** Tên đăng nhập không có "@" sẽ được quy đổi thành email nội bộ của app. */
    public static String formatEmail(String inputUsernameOrEmail) {
        if (inputUsernameOrEmail == null) return "";
        String trimmed = inputUsernameOrEmail.trim().toLowerCase(Locale.ROOT);
        if (trimmed.contains("@")) {
            return trimmed;
        }
        return trimmed + EMAIL_DOMAIN;
    }

    private static boolean isDemoFallback(@Nullable Exception e) {
        if (e == null) return false;
        String msg = e.getLocalizedMessage();
        if (msg == null) msg = e.getMessage();
        if (msg != null) {
            String lower = msg.toLowerCase(Locale.ROOT);
            return lower.contains("api key not valid") || lower.contains("api key") || lower.contains("invalid api key");
        }
        return false;
    }

    // ---------------------------------------------------------------- AUTH

    /** Đăng ký xong sẽ đăng xuất để người dùng đăng nhập lại (đi qua luồng Login). */
    public void registerUserOnline(String usernameOrEmail, String password, ResultCallback callback) {
        if (mAuth == null) {
            if (callback != null) callback.onSuccess("Tạo tài khoản thành công! (Chế độ Demo)");
            return;
        }
        mAuth.createUserWithEmailAndPassword(formatEmail(usernameOrEmail), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        mAuth.signOut();
                        if (callback != null) callback.onSuccess("Tạo tài khoản thành công! Hãy đăng nhập.");
                    } else if (isDemoFallback(task.getException())) {
                        if (callback != null) callback.onSuccess("Tạo tài khoản thành công! (Chế độ Demo)");
                    } else if (callback != null) {
                        callback.onError(translateError(task.getException()));
                    }
                });
    }

    public void loginUserOnline(String usernameOrEmail, String password, ResultCallback callback) {
        if (mAuth == null) {
            if (callback != null) callback.onSuccess("Đăng nhập thành công! (Chế độ Demo)");
            return;
        }
        mAuth.signInWithEmailAndPassword(formatEmail(usernameOrEmail), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (callback != null) callback.onSuccess("Đăng nhập thành công!");
                    } else if (isDemoFallback(task.getException())) {
                        if (callback != null) callback.onSuccess("Đăng nhập thành công! (Chế độ Demo)");
                    } else if (callback != null) {
                        callback.onError(translateError(task.getException()));
                    }
                });
    }

    /** Xác thực lại bằng mật khẩu hiện tại rồi mới đổi sang mật khẩu mới. */
    public void changePassword(String oldPassword, String newPassword, ResultCallback callback) {
        FirebaseUser user = mAuth != null ? mAuth.getCurrentUser() : null;
        if (user == null || user.getEmail() == null) {
            if (callback != null) callback.onSuccess("Đã đổi mật khẩu thành công! (Chế độ Demo)");
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), oldPassword);
        user.reauthenticate(credential).addOnCompleteListener(reauthTask -> {
            if (!reauthTask.isSuccessful()) {
                Exception e = reauthTask.getException();
                if (isDemoFallback(e)) {
                    if (callback != null) callback.onSuccess("Đã đổi mật khẩu thành công! (Chế độ Demo)");
                    return;
                }
                if (callback != null) {
                    if (e instanceof FirebaseAuthInvalidCredentialsException) {
                        callback.onError("Mật khẩu hiện tại không đúng.");
                    } else {
                        callback.onError(translateError(e));
                    }
                }
                return;
            }
            user.updatePassword(newPassword).addOnCompleteListener(updateTask -> {
                if (callback == null) return;
                if (updateTask.isSuccessful()) {
                    callback.onSuccess("Đã đổi mật khẩu thành công!");
                } else if (isDemoFallback(updateTask.getException())) {
                    callback.onSuccess("Đã đổi mật khẩu thành công! (Chế độ Demo)");
                } else {
                    callback.onError(translateError(updateTask.getException()));
                }
            });
        });
    }

    public void signOut() {
        if (mAuth != null) {
            mAuth.signOut();
        }
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return mAuth != null ? mAuth.getCurrentUser() : null;
    }

    // ----------------------------------------------------------- FIRESTORE

    /** Đồng bộ phần thông tin chữ của hồ sơ lên Firestore (không đưa đường dẫn ảnh cục bộ lên cloud). */
    public void saveProfileOnline(UserProfile profile, ResultCallback callback) {
        FirebaseUser currentUser = mAuth != null ? mAuth.getCurrentUser() : null;
        if (mFirestore == null || profile == null || currentUser == null) {
            if (callback != null) callback.onSuccess("Đã lưu hồ sơ (Chế độ Demo).");
            return;
        }

        List<String> interests = profile.getInterests();
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", profile.getName());
        userMap.put("age", profile.getAge());
        userMap.put("location", profile.getLocation());
        userMap.put("school", profile.getSchool());
        userMap.put("major", profile.getMajor());
        userMap.put("bio", profile.getBio());
        userMap.put("interests", interests);
        userMap.put("updatedAt", FieldValue.serverTimestamp());

        mFirestore.collection("users")
                .document(currentUser.getUid())
                .set(userMap)
                .addOnSuccessListener(v -> {
                    if (callback != null) callback.onSuccess("Đã đồng bộ hồ sơ lên cloud.");
                })
                .addOnFailureListener(e -> {
                    if (isDemoFallback(e)) {
                        if (callback != null) callback.onSuccess("Đã lưu hồ sơ (Chế độ Demo).");
                    } else if (callback != null) {
                        callback.onError(e.getLocalizedMessage());
                    }
                });
    }

    /** Ghi báo cáo vi phạm vào collection "reports" để ban quản trị xem xét. */
    public void submitReport(UserProfile reported, String reason, ResultCallback callback) {
        FirebaseUser currentUser = mAuth != null ? mAuth.getCurrentUser() : null;
        if (mFirestore == null || reported == null || currentUser == null) {
            if (callback != null) callback.onSuccess("Đã ghi nhận báo cáo (Chế độ Demo).");
            return;
        }

        Map<String, Object> report = new HashMap<>();
        report.put("reporterUid", currentUser.getUid());
        report.put("reportedId", reported.getId());
        report.put("reportedName", reported.getName());
        report.put("reason", reason);
        report.put("createdAt", FieldValue.serverTimestamp());

        mFirestore.collection("reports")
                .add(report)
                .addOnSuccessListener(ref -> {
                    if (callback != null) callback.onSuccess("Đã gửi báo cáo.");
                })
                .addOnFailureListener(e -> {
                    if (isDemoFallback(e)) {
                        if (callback != null) callback.onSuccess("Đã ghi nhận báo cáo (Chế độ Demo).");
                    } else if (callback != null) {
                        callback.onError(e.getLocalizedMessage());
                    }
                });
    }

    // -------------------------------------------------------------- ERRORS

    public static String translateError(@Nullable Exception e) {
        if (e == null) return "Đã có lỗi xảy ra, vui lòng thử lại.";
        if (e instanceof FirebaseNetworkException) {
            return "Không có kết nối mạng. Vui lòng kiểm tra Internet.";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Bạn thử quá nhiều lần. Vui lòng đợi một lúc rồi thử lại.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Mật khẩu quá yếu (tối thiểu 6 ký tự).";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Tên đăng nhập / email này đã được đăng ký.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "Tài khoản không tồn tại hoặc đã bị vô hiệu hóa.";
        }
        if (e instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) e).getErrorCode();
            if ("ERROR_INVALID_EMAIL".equals(code)) return "Tên đăng nhập / email không hợp lệ.";
            if ("ERROR_OPERATION_NOT_ALLOWED".equals(code)) {
                return "Chưa bật đăng nhập Email/Password trong Firebase Console.";
            }
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Sai tên đăng nhập hoặc mật khẩu.";
        }
        String msg = e.getLocalizedMessage();
        return msg != null ? msg : "Đã có lỗi xảy ra, vui lòng thử lại.";
    }
}
