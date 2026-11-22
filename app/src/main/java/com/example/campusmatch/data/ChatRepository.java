package com.example.campusmatch.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.example.campusmatch.models.ChatMessage;
import com.example.campusmatch.models.UserProfile;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Chat CHẾ ĐỘ DEMO, lưu trong SQLite trên máy: đối phương là hồ sơ mẫu nên tự động trả lời sau 3 giây.
 * Đây KHÔNG phải chat realtime giữa hai thiết bị. Khi có backend thật, thay phần gửi / nhận trong lớp
 * này bằng Firebase Realtime Database hoặc Firestore, giao diện ChatActivity không cần đổi.
 */
public class ChatRepository {

    public interface MessageListener {
        void onNewMessage(ChatMessage message);
    }

    private static final String PREF_READ = "pref_chat_read_marks";
    private static final long DEMO_REPLY_DELAY_MS = 3000L;

    private static ChatRepository instance;

    private final Context appContext;
    private final CampusMatchDbHelper dbHelper;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, List<MessageListener>> listeners = new HashMap<>();

    private ChatRepository(Context context) {
        appContext = context.getApplicationContext();
        dbHelper = new CampusMatchDbHelper(appContext);
    }

    public static synchronized ChatRepository getInstance(Context context) {
        if (instance == null) {
            instance = new ChatRepository(context);
        }
        return instance;
    }

    private static String key(String owner, String partnerId) {
        return owner + "|" + partnerId;
    }

    private static String nowLabel(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(millis));
    }

    // ------------------------------------------------------------ QUERIES

    public List<ChatMessage> getHistory(String owner, String partnerId) {
        return dbHelper.getChatHistory(owner, partnerId);
    }

    public ChatMessage getLastMessage(String owner, String partnerId) {
        return dbHelper.getLastMessage(owner, partnerId);
    }

    public void markRead(String owner, String partnerId) {
        SharedPreferences prefs = appContext.getSharedPreferences(PREF_READ, Context.MODE_PRIVATE);
        prefs.edit().putLong(key(owner, partnerId), System.currentTimeMillis()).apply();
    }

    public boolean hasUnread(String owner, String partnerId) {
        ChatMessage last = dbHelper.getLastMessage(owner, partnerId);
        if (last == null || last.isSentByMe()) return false;
        SharedPreferences prefs = appContext.getSharedPreferences(PREF_READ, Context.MODE_PRIVATE);
        return last.getCreatedAt() > prefs.getLong(key(owner, partnerId), 0L);
    }

    // ----------------------------------------------------------- LISTENERS

    public void registerMessageListener(String owner, String partnerId, MessageListener listener) {
        String k = key(owner, partnerId);
        List<MessageListener> list = listeners.get(k);
        if (list == null) {
            list = new ArrayList<>();
            listeners.put(k, list);
        }
        list.add(listener);
    }

    public void unregisterMessageListener(String owner, String partnerId, MessageListener listener) {
        List<MessageListener> list = listeners.get(key(owner, partnerId));
        if (list != null) list.remove(listener);
    }

    private void notifyListeners(String owner, String partnerId, ChatMessage message) {
        List<MessageListener> list = listeners.get(key(owner, partnerId));
        if (list == null) return;
        for (MessageListener l : new ArrayList<>(list)) {
            l.onNewMessage(message);
        }
    }

    // ------------------------------------------------------------- SENDING

    public void sendMessage(String owner, UserProfile partner, String text) {
        long now = System.currentTimeMillis();
        ChatMessage message = new ChatMessage("msg_" + now, "me", text, nowLabel(now), true, now);
        dbHelper.saveChatMessage(owner, partner.getId(), message);
        notifyListeners(owner, partner.getId(), message);

        scheduleDemoReply(owner, partner, text);
    }

    private void scheduleDemoReply(String owner, UserProfile partner, String userText) {
        mainHandler.postDelayed(() -> {
            long now = System.currentTimeMillis();
            ChatMessage reply = new ChatMessage("msg_" + now, partner.getId(), pickReply(userText), nowLabel(now), false, now);
            dbHelper.saveChatMessage(owner, partner.getId(), reply);
            notifyListeners(owner, partner.getId(), reply);
        }, DEMO_REPLY_DELAY_MS);
    }

    private static boolean isGreeting(String lowerText) {
        for (String token : lowerText.split("[^\\p{L}]+")) {
            if (token.equals("hi") || token.equals("hello") || token.equals("chào")) return true;
        }
        return false;
    }

    private String pickReply(String userText) {
        String lower = userText.toLowerCase(Locale.ROOT);
        if (userText.contains("👍")) {
            return "👍 Thích quá nè!";
        } else if (isGreeting(lower)) {
            return "Chào bạn nha! Hôm nay bạn đi học ở trường vui không? 😄";
        } else if (lower.contains("cafe") || lower.contains("cà phê")) {
            return "Ý hay đó! Khi nào rảnh tụi mình đi cafe ở khu ĐHQG nha ☕";
        }
        return "Cảm ơn bạn! Rất vui được trò chuyện với bạn 😊";
    }
}
