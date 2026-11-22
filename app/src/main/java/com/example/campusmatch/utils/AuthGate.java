package com.example.campusmatch.utils;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import com.example.campusmatch.LoginActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.RegisterActivity;
import com.example.campusmatch.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * Cổng kiểm tra xác thực người dùng. Quản lý việc hiển thị BottomSheet "Đăng nhập để tiếp tục" khi khách thực hiện thao tác cần tài khoản.
 */
public final class AuthGate {

    private AuthGate() {}

    /**
     * Kiểm tra xem người dùng đã đăng nhập chưa.
     * Nếu đã đăng nhập: thực thi action (nếu có) và trả về true.
     * Nếu là khách: hiển thị BottomSheet yêu cầu đăng nhập và trả về false.
     */
    public static boolean requireLogin(Context context, Runnable onAlreadyLoggedInAction) {
        SessionManager session = new SessionManager(context);
        if (session.isLoggedIn()) {
            if (onAlreadyLoggedInAction != null) {
                onAlreadyLoggedInAction.run();
            }
            return true;
        }

        showLoginBottomSheet(context);
        return false;
    }

    public static boolean requireLogin(Context context) {
        return requireLogin(context, null);
    }

    public static void showLoginBottomSheet(Context context) {
        showLoginBottomSheet(context, null, null);
    }

    public static void showLoginBottomSheet(Context context, String title, String message) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_require_login, null);
        dialog.setContentView(view);

        // Tự động kéo/trượt lên toàn bộ chiều cao (STATE_EXPANDED) ngay khi hiển thị, người dùng không cần vuốt kéo lên thủ công
        dialog.setOnShowListener(d -> {
            BottomSheetDialog bsd = (BottomSheetDialog) d;
            View bottomSheet = bsd.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                com.google.android.material.bottomsheet.BottomSheetBehavior<View> behavior =
                        com.google.android.material.bottomsheet.BottomSheetBehavior.from(bottomSheet);
                behavior.setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });

        android.widget.TextView tvTitle = view.findViewById(R.id.tvSheetTitle);
        android.widget.TextView tvMsg = view.findViewById(R.id.tvSheetMessage);

        if (tvTitle != null && title != null) tvTitle.setText(title);
        if (tvMsg != null && message != null) tvMsg.setText(message);

        Button btnLogin = view.findViewById(R.id.btnSheetLogin);
        Button btnRegister = view.findViewById(R.id.btnSheetRegister);
        Button btnLater = view.findViewById(R.id.btnSheetLater);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                dialog.dismiss();
                context.startActivity(new Intent(context, LoginActivity.class));
            });
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> {
                dialog.dismiss();
                context.startActivity(new Intent(context, RegisterActivity.class));
            });
        }

        if (btnLater != null) {
            btnLater.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
