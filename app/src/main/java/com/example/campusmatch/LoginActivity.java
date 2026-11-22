package com.example.campusmatch;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.campusmatch.data.FirebaseRepository;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    /** RegisterActivity truyền tên đăng nhập vừa tạo sang đây (KHÔNG truyền mật khẩu). */
    public static final String EXTRA_PREFILL_USERNAME = "extra_prefill_username";

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        String prefill = getIntent().getStringExtra(EXTRA_PREFILL_USERNAME);
        if (prefill != null && !prefill.isEmpty()) {
            etUsername.setText(prefill);
            etPassword.requestFocus();
        }

        ImageView btnClose = findViewById(R.id.btnCloseLogin);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        setupPasswordToggle();
        setupSpannableTexts();

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void setupPasswordToggle() {
        ImageView ivTogglePassword = findViewById(R.id.ivTogglePassword);
        if (ivTogglePassword == null) return;

        ivTogglePassword.setOnClickListener(new android.view.View.OnClickListener() {
            private boolean isPasswordVisible = false;

            @Override
            public void onClick(android.view.View v) {
                isPasswordVisible = !isPasswordVisible;
                if (isPasswordVisible) {
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    ivTogglePassword.setImageResource(R.drawable.ic_eye_visible);
                } else {
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    ivTogglePassword.setImageResource(R.drawable.ic_eye_hidden);
                }
                etPassword.setSelection(etPassword.getText().length());
            }
        });
    }

    private void setupSpannableTexts() {
        if (tvSignUp != null) {
            String text = getString(R.string.dont_have_account);
            SpannableString ss = new SpannableString(text);
            int startIndex = text.indexOf("Sign up.");
            if (startIndex != -1) {
                ss.setSpan(new ForegroundColorSpan(Color.parseColor("#0095F6")), startIndex, startIndex + 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), startIndex, startIndex + 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            tvSignUp.setText(ss);
            // Không finish() để Login vẫn nằm trong back stack
            tvSignUp.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        }

        TextView tvForgot = findViewById(R.id.tvForgot);
        if (tvForgot != null) {
            String forgotText = getString(R.string.forgot_password);
            SpannableString ssForgot = new SpannableString(forgotText);
            int helpIndex = forgotText.indexOf("Get help signing in.");
            if (helpIndex != -1) {
                ssForgot.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), helpIndex, helpIndex + 20, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            tvForgot.setText(ssForgot);
        }
    }

    private void attemptLogin() {
        final String username = etUsername.getText().toString().trim();
        final String password = etPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        // Phiên đăng nhập chỉ được tạo khi Firebase xác thực THÀNH CÔNG
        FirebaseRepository.getInstance().loginUserOnline(username, password, new FirebaseRepository.ResultCallback() {
            @Override
            public void onSuccess(String message) {
                FirebaseUser user = FirebaseRepository.getInstance().getCurrentUser();
                new SessionManager(LoginActivity.this).createLoginSession(username, user != null ? user.getUid() : null);

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
