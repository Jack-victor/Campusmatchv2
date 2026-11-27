package com.example.campusmatch;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.campusmatch.data.FirebaseRepository;

public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private EditText etRegUsername, etRegPassword, etRegConfirmPassword;
    private Button btnRegisterSubmit;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        etRegUsername = findViewById(R.id.etRegUsername);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        setupPasswordToggle(R.id.ivToggleRegPassword, etRegPassword);
        setupPasswordToggle(R.id.ivToggleRegConfirmPassword, etRegConfirmPassword);

        String loginText = "Already have an account? Log in.";
        SpannableString ss = new SpannableString(loginText);
        int startIndex = loginText.indexOf("Log in.");
        if (startIndex != -1) {
            ss.setSpan(new ForegroundColorSpan(Color.parseColor("#0095F6")), startIndex, startIndex + 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), startIndex, startIndex + 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvBackToLogin.setText(ss);
        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        ImageView btnClose = findViewById(R.id.btnCloseRegister);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        btnRegisterSubmit.setOnClickListener(v -> attemptRegister());
    }

    private void setupPasswordToggle(int toggleId, EditText target) {
        ImageView toggle = findViewById(toggleId);
        if (toggle == null || target == null) return;

        toggle.setOnClickListener(new android.view.View.OnClickListener() {
            private boolean isVisible = false;

            @Override
            public void onClick(android.view.View v) {
                isVisible = !isVisible;
                if (isVisible) {
                    target.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    toggle.setImageResource(R.drawable.ic_eye_visible);
                } else {
                    target.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    toggle.setImageResource(R.drawable.ic_eye_hidden);
                }
                target.setSelection(target.getText().length());
            }
        });
    }

    private void attemptRegister() {
        final String username = etRegUsername.getText().toString().trim();
        String password = etRegPassword.getText().toString();
        String confirmPass = etRegConfirmPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean looksLikeEmail = username.contains("@");
        if (looksLikeEmail && !Patterns.EMAIL_ADDRESS.matcher(username).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!looksLikeEmail && !username.matches("[A-Za-z0-9._-]{3,30}")) {
            Toast.makeText(this, "Tên đăng nhập gồm 3-30 ký tự: chữ, số, dấu . _ - (hoặc dùng email)", Toast.LENGTH_LONG).show();
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            Toast.makeText(this, "Mật khẩu tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ô xác minh hiện chỉ là cam kết của người dùng; xác minh MSSV thật có thể bổ sung ở bước sau
        CheckBox cbVerifyIdentity = findViewById(R.id.cbVerifyIdentity);
        if (cbVerifyIdentity != null && !cbVerifyIdentity.isChecked()) {
            Toast.makeText(this, "Vui lòng tích chọn xác minh danh tính", Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegisterSubmit.setEnabled(false);

        // Chỉ báo thành công và chuyển màn hình khi Firebase tạo tài khoản THÀNH CÔNG
        FirebaseRepository.getInstance(this).registerUserOnline(username, password, new FirebaseRepository.ResultCallback() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                intent.putExtra(LoginActivity.EXTRA_PREFILL_USERNAME, username);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                btnRegisterSubmit.setEnabled(true);
                Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
