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
 * SQLite cục bộ: tin nhắn chat, thông báo, tài khoản người dùng và báo cáo.
 */
public class CampusMatchDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusMatchDB.db";
    private static final int DATABASE_VERSION = 3;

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

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_USERNAME = "username";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_CREATED_AT = "created_at";

    // Reports table
    private static final String TABLE_REPORTS = "reports";
    private static final String COLUMN_REPORT_ID = "id";
    private static final String COLUMN_REPORT_REPORTER = "reporter";
    private static final String COLUMN_REPORTED_ID = "reported_id";
    private static final String COLUMN_REPORTED_NAME = "reported_name";
    private static final String COLUMN_REPORT_REASON = "reason";
    private static final String COLUMN_REPORT_CREATED_AT = "created_at";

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

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_USERNAME + " TEXT PRIMARY KEY, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_CREATED_AT + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_REPORTS + " (" +
                COLUMN_REPORT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_REPORT_REPORTER + " TEXT, " +
                COLUMN_REPORTED_ID + " TEXT, " +
                COLUMN_REPORTED_NAME + " TEXT, " +
                COLUMN_REPORT_REASON + " TEXT, " +
                COLUMN_REPORT_CREATED_AT + " INTEGER)");

        // Thông báo mẫu
        db.execSQL("INSERT INTO " + TABLE_NOTIFICATIONS + " (" + COLUMN_NOTIF_TITLE + ", " + COLUMN_NOTIF_CONTENT + ", " + COLUMN_NOTIF_TIME + ") VALUES " +
                "('Chào mừng!', 'Chào mừng bạn tham gia cộng đồng CampusMatch ĐHQG TP.HCM 🎉', '1 giờ trước'), " +
                "('Lượt thích mới', 'Minh Anh đã gửi Super Like cho bạn! ⭐ Vào tab Kết nối để thích lại.', '10 phút trước')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_OWNER + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_PARTNER_ID + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_MESSAGES + " ADD COLUMN " + COLUMN_CREATED_AT + " INTEGER NOT NULL DEFAULT 0");
            createMessageIndex(db);
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                    COLUMN_USER_USERNAME + " TEXT PRIMARY KEY, " +
                    COLUMN_USER_PASSWORD + " TEXT, " +
                    COLUMN_USER_CREATED_AT + " INTEGER)");
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_REPORTS + " (" +
                    COLUMN_REPORT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_REPORT_REPORTER + " TEXT, " +
                    COLUMN_REPORTED_ID + " TEXT, " +
                    COLUMN_REPORTED_NAME + " TEXT, " +
                    COLUMN_REPORT_REASON + " TEXT, " +
                    COLUMN_REPORT_CREATED_AT + " INTEGER)");
        }
    }

    private void createMessageIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_chat_owner_partner ON " + TABLE_MESSAGES +
                " (" + COLUMN_OWNER + ", " + COLUMN_PARTNER_ID + ", " + COLUMN_CREATED_AT + ")");
    }

    // ------------------------------------------------------------- USERS (SQLite Auth)

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_USERNAME, username);
        values.put(COLUMN_USER_PASSWORD, password);
        values.put(COLUMN_USER_CREATED_AT, System.currentTimeMillis());
        long id = db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return id != -1;
    }

    public boolean verifyUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_USERNAME},
                COLUMN_USER_USERNAME + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (!verifyUser(username, oldPassword)) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, values, COLUMN_USER_USERNAME + "=?", new String[]{username});
        return rows > 0;
    }

    // ------------------------------------------------------------- REPORTS (SQLite Reports)

    public void addReport(String reporter, String reportedId, String reportedName, String reason) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REPORT_REPORTER, reporter);
        values.put(COLUMN_REPORTED_ID, reportedId);
        values.put(COLUMN_REPORTED_NAME, reportedName);
        values.put(COLUMN_REPORT_REASON, reason);
        values.put(COLUMN_REPORT_CREATED_AT, System.currentTimeMillis());
        db.insert(TABLE_REPORTS, null, values);
    }

    // ------------------------------------------------------------- CHAT

    public void saveChatMessage(String owner, String partnerId, ChatMessage message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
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
