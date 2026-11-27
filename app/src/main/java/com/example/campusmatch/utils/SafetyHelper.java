package com.example.campusmatch.utils;

import android.content.Context;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.campusmatch.data.FirebaseRepository;
import com.example.campusmatch.models.UserProfile;

/**
 * Hộp thoại báo cáo vi phạm dùng chung cho trang chi tiết hồ sơ và màn hình chat.
 * Báo cáo được ghi vào Firestore (collection "reports"); thông báo cho người dùng phản ánh đúng kết quả gửi.
 */
public final class SafetyHelper {

    private static final String[] REPORT_REASONS = {
            "Tài khoản giả mạo",
            "Nội dung tin nhắn / hình ảnh vi phạm chuẩn mực",
            "Ngôn từ không phù hợp",
            "Khác"
    };

    private SafetyHelper() {
    }

    public static void showReportDialog(Context context, UserProfile profile) {
        new AlertDialog.Builder(context)
                .setTitle("🚩 Báo cáo " + profile.getName())
                .setItems(REPORT_REASONS, (dialog, which) -> submit(context, profile, REPORT_REASONS[which]))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private static void submit(Context context, UserProfile profile, String reason) {
        final Context appContext = context.getApplicationContext();
        FirebaseRepository.getInstance(context).submitReport(profile, reason, new FirebaseRepository.ResultCallback() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(appContext, "Đã gửi báo cáo. Cảm ơn bạn đã giúp cộng đồng an toàn hơn!", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(appContext, "Chưa gửi được báo cáo: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
