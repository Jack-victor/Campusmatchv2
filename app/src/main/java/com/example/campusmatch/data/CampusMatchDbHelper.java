package com.example.campusmatch.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.campusmatch.models.ChatMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite cục bộ: tin nhắn chat (tách theo tài khoản + đối phương) và thông báo.
 *
 * v2: bỏ hẳn bảng users (mật khẩu không còn được lưu trên máy - xác thực do Firebase Auth đảm nhiệm),
 *     thêm owner / partner_id / created_at cho chat_messages. Nâng cấp bằng ALTER TABLE, KHÔNG xóa dữ liệu.
 */
public class CampusMatchDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusMatchDB.db";
    private static final int DATABASE_VERSION = 2;

    // Chat messages table
    private static final String TABLE_MESSAGES = "chat_messages";
    private static final String COLUMN_MSG_ID = "msg_id";
    private static final String COLUMN_OWNER = "owner";
    private static final String COLUMN_PARTNER_ID = "partner_id";
    private static final String COLUMN_PARTNER_NAME = "partner_name";
    private static final String COLUMN_TEXT = "text";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_CREATED_AT = "created_at";
    private static final String COLUMN_IS_SENT_BY_ME = "is_sent_by_me";

    // Notifications table
    private static final String TABLE_NOTIFICATIONS = "notifications";
    private static final String COLUMN_NOTIF_ID = "notif_id";
    private static final String COLUMN_NOTIF_TITLE = "title";
    private static final String COLUMN_NOTIF_CONTENT = "content";
    private static final String COLUMN_NOTIF_TIME = "time";

    public CampusMatchDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_MESSAGES + " (" +
                COLUMN_MSG_ID + " TEXT PRIMARY KEY, " +
                COLUMN_OWNER + " TEXT NOT NULL DEFAULT '', " +
                COLUMN_PARTNER_ID + " TEXT NOT NULL DEFAULT '', " +
                COLUMN_PARTNER_NAME + " TEXT, " +
                COLUMN_TEXT + " TEXT, " +
                COLUMN_TIMESTAMP + " TEXT, " +
                COLUMN_CREATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                COLUMN_IS_SENT_BY_ME + " INTEGER)");
        createMessageIndex(db);

        db.execSQL("CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOTIF_TITLE + " TEXT, " +
                COLUMN_NOTIF_CONTENT + " TEXT, " +
                COLUMN_NOTIF_TIME + " TEXT)");

        // Thông báo mẫu (chỉ nêu những sự kiện có thật trong dữ liệu demo)
        db.execSQL("INSERT INTO " + TABLE_NOTIFICATIONS + " (" + COLUMN_NOTIF_TITLE + ", " + COLUMN_NOTIF_CONTENT + ", " + COLUMN_NOTIF_TIME + ") VALUES " +
                "('Chào mừng!', 'Chào mừng bạn tham gia cộng đồng CampusMatch ĐHQG TP.HCM 🎉', '1 giờ trước'), " +
                "('Lượt thích mới', 'Minh Anh đã gửi Super Like cho bạn! ⭐ Vào tab Kết nối để thích lại.', '10 phút trước')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Mật khẩu dạng plaintext không được phép tồn tại trên máy
            db.execSQL("DROP TABLE IF EXISTS users");

            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_OWNER + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_PARTNER_ID + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_CREATED_AT + " INTEGER NOT NULL DEFAULT 0");
            createMessageIndex(db);
        }
    }

    private void createMessageIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_chat_owner_partner ON " + TABLE_MESSAGES +
                " (" + COLUMN_OWNER + ", " + COLUMN_PARTNER_ID + ", " + COLUMN_CREATED_AT + ")");
    }

    // ------------------------------------------------------------- CHAT

    public void saveChatMessage(String owner, String partnerId, ChatMessage message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // Khóa gộp owner|partner|id để hai tài khoản không ghi đè tin nhắn của nhau
        values.put(COLUMN_MSG_ID, owner + "|" + partnerId + "|" + message.getId());
        values.put(COLUMN_OWNER, owner);
        values.put(COLUMN_PARTNER_ID, partnerId);
        values.put(COLUMN_TEXT, message.getText());
        values.put(COLUMN_TIMESTAMP, message.getTimestamp());
        values.put(COLUMN_CREATED_AT, message.getCreatedAt());
        values.put(COLUMN_IS_SENT_BY_ME, message.isSentByMe() ? 1 : 0);

        db.insertWithOnConflict(TABLE_MESSAGES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<ChatMessage> getChatHistory(String owner, String partnerId) {
        List<ChatMessage> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MESSAGES, null,
                COLUMN_OWNER + "=? AND " + COLUMN_PARTNER_ID + "=?",
                new String[]{owner, partnerId}, null, null,
                COLUMN_CREATED_AT + " ASC, rowid ASC");
        try {
            while (cursor.moveToNext()) {
                list.add(readMessage(cursor));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /** Tin nhắn mới nhất của một cuộc trò chuyện, hoặc null nếu chưa có tin nào. */
    public ChatMessage getLastMessage(String owner, String partnerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MESSAGES, null,
                COLUMN_OWNER + "=? AND " + COLUMN_PARTNER_ID + "=?",
                new String[]{owner, partnerId}, null, null,
                COLUMN_CREATED_AT + " DESC, rowid DESC", "1");
        try {
            if (cursor.moveToFirst()) {
                return readMessage(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    private ChatMessage readMessage(Cursor cursor) {
        String id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MSG_ID));
        String text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP));
        long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT));
        boolean isSentByMe = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_SENT_BY_ME)) == 1;
        return new ChatMessage(id, isSentByMe ? "me" : "partner", text, time, isSentByMe, createdAt);
    }

    // ---------------------------------------------------- NOTIFICATIONS

    public List<NotificationItem> getNotifications() {
        List<NotificationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_NOTIFICATIONS, null, null, null, null, null, COLUMN_NOTIF_ID + " DESC");
        try {
            while (cursor.moveToNext()) {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_CONTENT));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TIME));
                list.add(new NotificationItem(title, content, time));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public static class NotificationItem {
        private final String title;
        private final String content;
        private final String time;

        public NotificationItem(String title, String content, String time) {
            this.title = title;
            this.content = content;
            this.time = time;
        }

        public String getTitle() { return title; }
        public String getContent() { return content; }
        public String getTime() { return time; }
    }
}
