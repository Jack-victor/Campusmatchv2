package com.example.campusmatch;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.campusmatch.data.FirebaseRepository;

public class ChangePasswordActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private ImageView btnPassBack;
    private EditText etOldPassword, etNewPassword, etConfirmNewPassword;
    private Button btnSubmitChangePass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        btnPassBack = findViewById(R.id.btnPassBack);
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSubmitChangePass = findViewById(R.id.btnSubmitChangePass);

        btnPassBack.setOnClickListener(v -> finish());
        btnSubmitChangePass.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPass = etOldPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirmPass = etConfirmNewPassword.getText().toString();

        if (TextUtils.isEmpty(oldPass) || TextUtils.isEmpty(newPass) || TextUtils.isEmpty(confirmPass)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPass.length() < MIN_PASSWORD_LENGTH) {
            Toast.makeText(this, "Mật khẩu mới tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu mới không trùng khớp", Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPass.equals(oldPass)) {
            Toast.makeText(this, "Mật khẩu mới phải khác mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmitChangePass.setEnabled(false);

        // Xác thực lại mật khẩu hiện tại rồi cập nhật trên Firebase Auth
        FirebaseRepository.getInstance(this).changePassword(oldPass, newPass, new FirebaseRepository.ResultCallback() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(ChangePasswordActivity.this, message + " 🔒", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String error) {
                btnSubmitChangePass.setEnabled(true);
                Toast.makeText(ChangePasswordActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
