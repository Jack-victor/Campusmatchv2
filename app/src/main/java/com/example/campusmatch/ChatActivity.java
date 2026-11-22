package com.example.campusmatch;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusmatch.adapters.ChatMessageAdapter;
import com.example.campusmatch.data.BlockManager;
import com.example.campusmatch.data.ChatRepository;
import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.models.ChatMessage;
import com.example.campusmatch.models.UserProfile;
import com.example.campusmatch.utils.SafetyHelper;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class ChatActivity extends AppCompatActivity implements ChatRepository.MessageListener {

    public static final String EXTRA_PARTNER_PROFILE = "extra_partner_profile";
    public static final String EXTRA_INITIAL_MESSAGE = "extra_initial_message";

    private ImageView btnChatBack, btnChatInfo, btnSendMessage;
    private ShapeableImageView ivChatAvatar;
    private TextView tvChatPartnerName, tvChatPartnerStatus;
    private RecyclerView rvChatMessages;
    private EditText etMessageInput;

    private ChatMessageAdapter chatAdapter;
    private UserProfile partnerProfile;
    private ChatRepository chatRepository;
    private String ownerKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        btnChatBack = findViewById(R.id.btnChatBack);
        btnChatInfo = findViewById(R.id.btnChatInfo);
        ivChatAvatar = findViewById(R.id.ivChatAvatar);
        tvChatPartnerName = findViewById(R.id.tvChatPartnerName);
        tvChatPartnerStatus = findViewById(R.id.tvChatPartnerStatus);
        rvChatMessages = findViewById(R.id.rvChatMessages);
        etMessageInput = findViewById(R.id.etMessageInput);
        btnSendMessage = findViewById(R.id.btnSendMessage);

        ownerKey = new SessionManager(this).getUserKey();
        chatRepository = ChatRepository.getInstance(this);

        btnChatBack.setOnClickListener(v -> finish());
        if (btnChatInfo != null) {
            btnChatInfo.setOnClickListener(v -> showChatSafetyOptions());
        }

        if (getIntent().hasExtra(EXTRA_PARTNER_PROFILE)) {
            partnerProfile = (UserProfile) getIntent().getSerializableExtra(EXTRA_PARTNER_PROFILE);
        }
        if (partnerProfile == null) {
            partnerProfile = MockDataProvider.getSampleProfiles().get(0);
        }

        tvChatPartnerName.setText(partnerProfile.getFormattedNameAge());
        ivChatAvatar.setImageResource(partnerProfile.getAvatarDrawableRes());
        if (tvChatPartnerStatus != null) {
            // Nói rõ đây là chế độ demo, không giả vờ "đang hoạt động"
            tvChatPartnerStatus.setText("Chế độ demo · tự động trả lời");
        }

        List<ChatMessage> chatMessages = chatRepository.getHistory(ownerKey, partnerProfile.getId());
        chatAdapter = new ChatMessageAdapter(chatMessages, partnerProfile.getAvatarDrawableRes());

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(chatAdapter);

        chatRepository.registerMessageListener(ownerKey, partnerProfile.getId(), this);
        chatRepository.markRead(ownerKey, partnerProfile.getId());

        if (getIntent().hasExtra(EXTRA_INITIAL_MESSAGE)) {
            String initialMessage = getIntent().getStringExtra(EXTRA_INITIAL_MESSAGE);
            if (!TextUtils.isEmpty(initialMessage)) {
                etMessageInput.setText(initialMessage);
            }
        }

        // Nút đổi giữa Like 👍 (ô trống) và Gửi (có chữ)
        updateSendButtonState();
        etMessageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSendButtonState();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSendMessage.setOnClickListener(v -> sendMessage());
    }

    @Override
    public void onNewMessage(ChatMessage message) {
        if (chatAdapter == null) return;
        chatAdapter.addMessage(message);
        rvChatMessages.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
        if (!message.isSentByMe()) {
            chatRepository.markRead(ownerKey, partnerProfile.getId());
        }
    }

    private void showChatSafetyOptions() {
        String[] options = {"🚩 Báo cáo tài khoản", "🚫 Chặn " + partnerProfile.getName()};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("⚙️ Tùy chọn an toàn")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        SafetyHelper.showReportDialog(this, partnerProfile);
                    } else if (which == 1) {
                        BlockManager.blockUser(this, partnerProfile.getId());
                        Toast.makeText(this, "Đã chặn người dùng " + partnerProfile.getName(), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }

    private void updateSendButtonState() {
        String text = etMessageInput.getText().toString().trim();
        btnSendMessage.setImageResource(TextUtils.isEmpty(text) ? R.drawable.ic_like_thumb : R.drawable.ic_send_messenger);
    }

    private void sendMessage() {
        String text = etMessageInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            text = "👍";
        }
        chatRepository.sendMessage(ownerKey, partnerProfile, text);
        etMessageInput.setText("");
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (chatRepository != null && partnerProfile != null) {
            chatRepository.markRead(ownerKey, partnerProfile.getId());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chatRepository != null && partnerProfile != null) {
            chatRepository.unregisterMessageListener(ownerKey, partnerProfile.getId(), this);
        }
    }
}
